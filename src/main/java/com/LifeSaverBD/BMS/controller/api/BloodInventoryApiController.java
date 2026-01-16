package com.LifeSaverBD.BMS.controller.api;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.LifeSaverBD.BMS.entity.BloodInventory;
import com.LifeSaverBD.BMS.entity.User;
import com.LifeSaverBD.BMS.repository.BloodInventoryRepository;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/hospital/inventory")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173"}, allowCredentials = "true")
public class BloodInventoryApiController {

    @Autowired
    private BloodInventoryRepository bloodInventoryRepository;

    /**
     * Get Blood Inventory for logged-in hospital
     */
    @GetMapping
    public ResponseEntity<?> getInventory(HttpSession session) {
        User loggedInUser = (User) session.getAttribute("user");

        if (loggedInUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "User not authenticated"));
        }

        if (loggedInUser.getRole() != User.UserRole.HOSPITAL) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Access denied. Only hospitals can access inventory."));
        }

        Long hospitalId = loggedInUser.getId();
        List<BloodInventory> inventory = bloodInventoryRepository.findByHospitalIdOrderByBloodGroup(hospitalId);

        // Calculate statistics
        Integer totalUnits = bloodInventoryRepository.getTotalUnitsAvailableByHospitalId(hospitalId);
        Integer reservedUnits = bloodInventoryRepository.getTotalUnitsReservedByHospitalId(hospitalId);
        Long lowStockCount = bloodInventoryRepository.countLowStockByHospitalId(hospitalId);
        Integer expiringUnits = bloodInventoryRepository.getTotalExpiringWithinWeekByHospitalId(hospitalId);

        Map<String, Object> response = new HashMap<>();
        response.put("inventory", inventory);
        response.put("statistics", Map.of(
                "totalUnits", totalUnits != null ? totalUnits : 0,
                "reservedUnits", reservedUnits != null ? reservedUnits : 0,
                "lowStockCount", lowStockCount != null ? lowStockCount : 0,
                "expiringUnits", expiringUnits != null ? expiringUnits : 0));
        response.put("hospitalId", hospitalId);
        response.put("hospitalName", loggedInUser.getName());

        return ResponseEntity.ok(response);
    }

    /**
     * Get single blood type inventory
     */
    @GetMapping("/{bloodGroup}")
    public ResponseEntity<?> getInventoryByBloodGroup(@PathVariable String bloodGroup, HttpSession session) {
        User loggedInUser = (User) session.getAttribute("user");

        if (loggedInUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "User not authenticated"));
        }

        if (loggedInUser.getRole() != User.UserRole.HOSPITAL) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Access denied"));
        }

        Long hospitalId = loggedInUser.getId();
        BloodInventory inventory = bloodInventoryRepository
                .findByHospitalIdAndBloodGroup(hospitalId, bloodGroup)
                .orElse(null);

        if (inventory == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Blood type not found in inventory"));
        }

        return ResponseEntity.ok(inventory);
    }

    /**
     * Update blood inventory
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateInventory(@PathVariable Long id,
            @RequestBody BloodInventory updatedInventory,
            HttpSession session) {
        User loggedInUser = (User) session.getAttribute("user");

        if (loggedInUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "User not authenticated"));
        }

        if (loggedInUser.getRole() != User.UserRole.HOSPITAL) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Access denied"));
        }

        BloodInventory inventory = bloodInventoryRepository.findById(id).orElse(null);

        if (inventory == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Inventory item not found"));
        }

        // Verify ownership
        if (!inventory.getHospitalId().equals(loggedInUser.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "You don't have permission to update this inventory"));
        }

        // Update fields
        inventory.setUnitsAvailable(updatedInventory.getUnitsAvailable());
        inventory.setUnitsReserved(updatedInventory.getUnitsReserved());
        inventory.setMinimumRequired(updatedInventory.getMinimumRequired());
        inventory.setExpiryWithinWeek(updatedInventory.getExpiryWithinWeek());
        inventory.setExpiryWithinMonth(updatedInventory.getExpiryWithinMonth());
        inventory.setLastUpdated(LocalDateTime.now());

        bloodInventoryRepository.save(inventory);

        return ResponseEntity.ok(Map.of(
                "message", "Inventory updated successfully",
                "inventory", inventory));
    }

    /**
     * Add units to inventory
     */
    @PostMapping("/{bloodGroup}/add")
    public ResponseEntity<?> addUnits(@PathVariable String bloodGroup,
            @RequestBody Map<String, Integer> request,
            HttpSession session) {
        User loggedInUser = (User) session.getAttribute("user");

        if (loggedInUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "User not authenticated"));
        }

        if (loggedInUser.getRole() != User.UserRole.HOSPITAL) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Access denied"));
        }

        Long hospitalId = loggedInUser.getId();
        Integer units = request.get("units");

        if (units == null || units <= 0) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Invalid units value"));
        }

        BloodInventory inventory = bloodInventoryRepository
                .findByHospitalIdAndBloodGroup(hospitalId, bloodGroup)
                .orElseGet(() -> {
                    // Create new inventory entry if doesn't exist
                    BloodInventory newInventory = new BloodInventory();
                    newInventory.setHospitalId(hospitalId);
                    newInventory.setBloodGroup(bloodGroup);
                    newInventory.setUnitsAvailable(0);
                    newInventory.setUnitsReserved(0);
                    newInventory.setMinimumRequired(10);
                    newInventory.setExpiryWithinWeek(0);
                    newInventory.setExpiryWithinMonth(0);
                    return newInventory;
                });

        inventory.setUnitsAvailable(inventory.getUnitsAvailable() + units);
        inventory.setLastUpdated(LocalDateTime.now());
        bloodInventoryRepository.save(inventory);

        return ResponseEntity.ok(Map.of(
                "message", "Units added successfully",
                "inventory", inventory));
    }

    /**
     * Remove units from inventory
     */
    @PostMapping("/{bloodGroup}/remove")
    public ResponseEntity<?> removeUnits(@PathVariable String bloodGroup,
            @RequestBody Map<String, Integer> request,
            HttpSession session) {
        User loggedInUser = (User) session.getAttribute("user");

        if (loggedInUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "User not authenticated"));
        }

        if (loggedInUser.getRole() != User.UserRole.HOSPITAL) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Access denied"));
        }

        Long hospitalId = loggedInUser.getId();
        Integer units = request.get("units");

        if (units == null || units <= 0) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Invalid units value"));
        }

        BloodInventory inventory = bloodInventoryRepository
                .findByHospitalIdAndBloodGroup(hospitalId, bloodGroup)
                .orElse(null);

        if (inventory == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Blood type not found in inventory"));
        }

        if (inventory.getUnitsAvailable() < units) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Insufficient units available"));
        }

        inventory.setUnitsAvailable(inventory.getUnitsAvailable() - units);
        inventory.setLastUpdated(LocalDateTime.now());
        bloodInventoryRepository.save(inventory);

        return ResponseEntity.ok(Map.of(
                "message", "Units removed successfully",
                "inventory", inventory));
    }

    /**
     * Delete inventory item
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteInventory(@PathVariable Long id, HttpSession session) {
        User loggedInUser = (User) session.getAttribute("user");

        if (loggedInUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "User not authenticated"));
        }

        if (loggedInUser.getRole() != User.UserRole.HOSPITAL) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Access denied"));
        }

        BloodInventory inventory = bloodInventoryRepository.findById(id).orElse(null);

        if (inventory == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Inventory item not found"));
        }

        // Verify ownership
        if (!inventory.getHospitalId().equals(loggedInUser.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "You don't have permission to delete this inventory"));
        }

        bloodInventoryRepository.delete(inventory);

        return ResponseEntity.ok(Map.of("message", "Inventory deleted successfully"));
    }
}

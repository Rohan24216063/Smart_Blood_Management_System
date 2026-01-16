package com.LifeSaverBD.BMS.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import com.LifeSaverBD.BMS.entity.BloodDonationRequest;
import com.LifeSaverBD.BMS.entity.BloodRequest;
import com.LifeSaverBD.BMS.entity.User;
import com.LifeSaverBD.BMS.repository.UserRepository;
import com.LifeSaverBD.BMS.service.BloodDonationService;
import com.LifeSaverBD.BMS.service.BloodRequestService;

@Controller
public class BloodRequestController {

    @Autowired
    private BloodRequestService bloodRequestService;

    @Autowired
    private BloodDonationService bloodDonationService;

    @Autowired
    private UserRepository userRepository;

    // Show blood request page (Simple standalone version)
    @GetMapping("/user/make-request")
    public String showMakeRequestPage(Model model, jakarta.servlet.http.HttpSession session) {
        // Check if user is logged in
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/login";
        }

        // Add user info to model
        model.addAttribute("userName", session.getAttribute("userName"));
        model.addAttribute("userEmail", session.getAttribute("userEmail"));

        return "user/make-blood-request-simple";
    }

    // View blood request offers
    @GetMapping("/user/blood-requests/offers/{id}")
    public String viewBloodRequestOffers(@PathVariable Long id, Model model, jakarta.servlet.http.HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/login";
        }

        model.addAttribute("requestId", id);
        return "user/blood-request-offers";
    }

    // Create new blood request (REST API)
    @PostMapping("/user/api/blood-request")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> createBloodRequest(
            @ModelAttribute BloodRequest bloodRequest,
            @RequestParam(value = "attachment", required = false) MultipartFile attachment,
            jakarta.servlet.http.HttpSession session) {

        Map<String, Object> response = new HashMap<>();

        try {
            // Get userId from session
            Long userId = (Long) session.getAttribute("userId");
            if (userId == null) {
                response.put("success", false);
                response.put("message", "Please login first!");
                return ResponseEntity.status(401).body(response);
            }

            BloodRequest savedRequest = bloodRequestService.createBloodRequest(bloodRequest, attachment, userId);
            response.put("success", true);
            response.put("message", "Blood request created successfully!");
            response.put("requestId", savedRequest.getId());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to create blood request: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // Get all blood requests
    @GetMapping("/api/blood-requests")
    @ResponseBody
    public ResponseEntity<List<BloodRequest>> getAllBloodRequests() {
        return ResponseEntity.ok(bloodRequestService.getAllBloodRequests());
    }

    // Get all blood requests (Alternative endpoint)
    @GetMapping("/api/blood-requests/all")
    @ResponseBody
    public ResponseEntity<List<BloodRequest>> getAllBloodRequestsAlt() {
        return ResponseEntity.ok(bloodRequestService.getAllBloodRequests());
    }

    // Get my blood requests
    @GetMapping("/api/my-blood-requests")
    @ResponseBody
    public ResponseEntity<List<BloodRequest>> getMyBloodRequests(jakarta.servlet.http.HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.ok(List.of());
        }
        return ResponseEntity.ok(bloodRequestService.getMyBloodRequestsByUserId(userId));
    }

    // Get blood request by ID
    @GetMapping("/api/blood-request/{id}")
    @ResponseBody
    public ResponseEntity<BloodRequest> getBloodRequestById(@PathVariable Long id) {
        return ResponseEntity.ok(bloodRequestService.getBloodRequestById(id));
    }

    // Update blood request
    @PutMapping("/user/api/blood-request/{id}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> updateBloodRequest(
            @PathVariable Long id,
            @ModelAttribute BloodRequest bloodRequest) {

        Map<String, Object> response = new HashMap<>();

        try {
            BloodRequest updated = bloodRequestService.updateBloodRequest(id, bloodRequest);
            response.put("success", true);
            response.put("message", "Blood request updated successfully!");
            response.put("request", updated);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to update: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // Update status
    @PatchMapping("/user/api/blood-request/{id}/status")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> updateStatus(
            @PathVariable Long id,
            @RequestParam String status) {

        Map<String, Object> response = new HashMap<>();

        try {
            BloodRequest.RequestStatus requestStatus = BloodRequest.RequestStatus.valueOf(status.toUpperCase());
            BloodRequest updated = bloodRequestService.updateStatus(id, requestStatus);
            response.put("success", true);
            response.put("message", "Status updated successfully!");
            response.put("request", updated);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to update status: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // Mark as interested
    @PostMapping("/api/blood-request/{id}/interested")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> markAsInterested(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();

        try {
            BloodRequest updated = bloodRequestService.incrementInterestedCount(id);
            response.put("success", true);
            response.put("message", "Marked as interested!");
            response.put("interestedCount", updated.getInterestedCount());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // Delete blood request
    @DeleteMapping("/api/blood-request/{id}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> deleteBloodRequest(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();

        try {
            bloodRequestService.deleteBloodRequest(id);
            response.put("success", true);
            response.put("message", "Blood request deleted successfully!");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to delete: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // Get requests by blood group
    @GetMapping("/api/blood-requests/blood-group/{bloodGroup}")
    @ResponseBody
    public ResponseEntity<List<BloodRequest>> getRequestsByBloodGroup(@PathVariable String bloodGroup) {
        return ResponseEntity.ok(bloodRequestService.getBloodRequestsByBloodGroup(bloodGroup));
    }

    // Get requests by status
    @GetMapping("/api/blood-requests/status/{status}")
    @ResponseBody
    public ResponseEntity<List<BloodRequest>> getRequestsByStatus(@PathVariable String status) {
        BloodRequest.RequestStatus requestStatus = BloodRequest.RequestStatus.valueOf(status.toUpperCase());
        return ResponseEntity.ok(bloodRequestService.getBloodRequestsByStatus(requestStatus));
    }

    // Get recent requests
    @GetMapping("/api/blood-requests/recent")
    @ResponseBody
    public ResponseEntity<List<BloodRequest>> getRecentRequests() {
        return ResponseEntity.ok(bloodRequestService.getRecentRequests());
    }

    // Get request by ID
    @GetMapping("/api/blood-requests/{id}")
    @ResponseBody
    public ResponseEntity<BloodRequest> getRequestById(@PathVariable Long id) {
        BloodRequest request = bloodRequestService.getBloodRequestById(id);
        if (request != null) {
            return ResponseEntity.ok(request);
        }
        return ResponseEntity.notFound().build();
    }

    // Mark as interested
    @PostMapping("/api/blood-requests/{id}/interested")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> markAsInterested(
            @PathVariable Long id,
            jakarta.servlet.http.HttpSession session) {
        Map<String, Object> response = new HashMap<>();

        try {
            Long userId = (Long) session.getAttribute("userId");
            if (userId == null) {
                response.put("success", false);
                response.put("message", "User not logged in");
                return ResponseEntity.status(401).body(response);
            }

            // Increment interested count
            bloodRequestService.incrementInterestedCount(id);

            response.put("success", true);
            response.put("message", "Interest registered successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }

    // Increment view count
    @PostMapping("/api/blood-requests/{id}/view")
    @ResponseBody
    public ResponseEntity<Void> incrementViewCount(@PathVariable Long id) {
        bloodRequestService.incrementViewCount(id);
        return ResponseEntity.ok().build();
    }

    // Get user's request history
    @GetMapping("/api/blood-requests/history")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getUserHistory(jakarta.servlet.http.HttpSession session) {
        Map<String, Object> response = new HashMap<>();

        try {
            Long userId = (Long) session.getAttribute("userId");
            if (userId == null) {
                return ResponseEntity.status(401).body(response);
            }

            List<BloodRequest> requested = bloodRequestService.getRequestsByUserId(userId);

            response.put("requested", requested);
            response.put("donated", List.of()); // Placeholder for donated history
            response.put("interested", List.of()); // Placeholder for interested history

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(response);
        }
    }

    // Get filtered blood requests
    @GetMapping("/api/blood-requests/filter")
    @ResponseBody
    public ResponseEntity<List<BloodRequest>> getFilteredRequests(
            @RequestParam(required = false) String bloodGroup,
            @RequestParam(required = false) String urgencyLevel,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String area,
            @RequestParam(required = false) String searchTerm) {

        List<BloodRequest> filteredRequests = bloodRequestService.getFilteredRequests(
                bloodGroup, urgencyLevel, status, city, area, searchTerm);

        return ResponseEntity.ok(filteredRequests);
    }

    // Get statistics
    @GetMapping("/api/blood-requests/statistics")
    @ResponseBody
    public ResponseEntity<Map<String, Long>> getStatistics() {
        Map<String, Long> stats = new HashMap<>();

        stats.put("total", bloodRequestService.getTotalRequestsCount());
        stats.put("pending", bloodRequestService.getPendingRequestsCount());
        stats.put("completed", bloodRequestService.getCompletedRequestsCount());
        stats.put("inProgress", bloodRequestService.getInProgressRequestsCount());

        return ResponseEntity.ok(stats);
    }

    // Get AI recommendations
    @GetMapping("/api/blood-requests/recommendations")
    @ResponseBody
    public ResponseEntity<List<BloodRequest>> getRecommendations(
            jakarta.servlet.http.HttpSession session) {

        // Get user's blood group from session or database
        Long userId = (Long) session.getAttribute("userId");
        String userBloodGroup = null;

        if (userId != null) {
            // You can fetch user's blood group from User entity
            // For now, returning emergency requests
        }

        List<BloodRequest> recommendations = bloodRequestService.getRecommendationsByBloodGroup(userBloodGroup);

        // Limit to top 5 recommendations
        if (recommendations.size() > 5) {
            recommendations = recommendations.subList(0, 5);
        }

        return ResponseEntity.ok(recommendations);
    }

    // Offer to donate blood for a request
    @PostMapping("/api/blood-requests/{id}/offer")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> offerBlood(
            @PathVariable Long id,
            @RequestParam(required = false) String message,
            @RequestParam(required = false) String donorPhone,
            @RequestParam(required = false) String donorLocation,
            jakarta.servlet.http.HttpSession session) {

        Map<String, Object> response = new HashMap<>();

        try {
            // Check if user is logged in
            Long userId = (Long) session.getAttribute("userId");
            if (userId == null) {
                response.put("success", false);
                response.put("message", "Please login to offer donation");
                return ResponseEntity.status(401).body(response);
            }

            // Get user and blood request
            User donor = userRepository.findById(userId).orElse(null);
            BloodRequest bloodRequest = bloodRequestService.getBloodRequestById(id);

            if (donor == null || bloodRequest == null) {
                response.put("success", false);
                response.put("message", "Invalid request");
                return ResponseEntity.badRequest().body(response);
            }

            // Check if blood group matches
            if (donor.getBloodGroup() != null && bloodRequest.getBloodGroup() != null
                    && !donor.getBloodGroup().equals(bloodRequest.getBloodGroup())) {
                response.put("success", false);
                response.put("message", "Your blood group (" + donor.getBloodGroup()
                        + ") doesn't match the required blood group (" + bloodRequest.getBloodGroup() + ")");
                return ResponseEntity.badRequest().body(response);
            }

            // Use default values if not provided
            String finalMessage = (message != null && !message.trim().isEmpty())
                    ? message : "I would like to donate blood for this request.";
            String finalPhone = (donorPhone != null && !donorPhone.trim().isEmpty())
                    ? donorPhone : donor.getPhone();
            String finalLocation = (donorLocation != null && !donorLocation.trim().isEmpty())
                    ? donorLocation : donor.getAddress();

            // Create donation offer
            BloodDonationRequest donationRequest = bloodDonationService.offerToDonate(
                    id, userId, finalMessage, finalPhone, finalLocation
            );

            response.put("success", true);
            response.put("message", "Your donation offer has been sent successfully!");
            response.put("donationRequestId", donationRequest.getId());
            return ResponseEntity.ok(response);

        } catch (IllegalStateException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to send donation offer: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
}

package com.LifeSaverBD.BMS.controller;

import com.LifeSaverBD.BMS.entity.Donor;
import com.LifeSaverBD.BMS.entity.User;
import com.LifeSaverBD.BMS.repository.DonorRepository;
import com.LifeSaverBD.BMS.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/donor")
public class DonorApiController {

    @Autowired
    private DonorRepository donorRepository;

    @Autowired
    private UserRepository userRepository;

    private final String UPLOAD_DIR = "src/main/resources/static/uploads/donor-documents/";

    /**
     * Register new donor
     */
    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> registerDonor(
            HttpSession session,
            @RequestParam("fullName") String fullName,
            @RequestParam("phone") String phone,
            @RequestParam(value = "email", required = false) String email,
            @RequestParam("dateOfBirth") String dateOfBirth,
            @RequestParam("bloodGroup") String bloodGroup,
            @RequestParam("district") String district,
            @RequestParam("thana") String thana,
            @RequestParam("address") String address,
            @RequestParam(value = "preferredArea", required = false) String preferredArea,
            @RequestParam(value = "lastDonationDate", required = false) String lastDonationDate,
            @RequestParam("weight") Integer weight,
            @RequestParam("availabilityStatus") String availabilityStatus,
            @RequestParam(value = "availableDate", required = false) String availableDate,
            @RequestParam(value = "healthConditions", required = false) String healthConditions,
            @RequestParam(value = "endorsement", required = false) String endorsement,
            @RequestParam(value = "nidFile", required = false) MultipartFile nidFile,
            @RequestParam(value = "healthFile", required = false) MultipartFile healthFile,
            @RequestParam(value = "donationFile", required = false) MultipartFile donationFile
    ) {
        try {
            Long userId = (Long) session.getAttribute("userId");
            
            if (userId == null) {
                return ResponseEntity.status(401).body(Map.of("success", false, "message", "Not logged in"));
            }

            // Check if user already registered as donor
            Optional<Donor> existingDonor = donorRepository.findByUserId(userId);
            if (existingDonor.isPresent()) {
                return ResponseEntity.ok(Map.of(
                    "success", false, 
                    "message", "You are already registered as a donor"
                ));
            }

            // Create donor entity
            Donor donor = new Donor();
            donor.setUserId(userId);
            donor.setFullName(fullName);
            donor.setPhone(phone);
            donor.setEmail(email);
            
            // Parse and set date of birth
            if (dateOfBirth != null && !dateOfBirth.isEmpty()) {
                donor.setDateOfBirth(LocalDate.parse(dateOfBirth));
            }
            
            donor.setBloodGroup(bloodGroup);
            donor.setDistrict(district);
            donor.setThana(thana);
            donor.setAddress(address);
            donor.setPreferredDonationArea(preferredArea);
            
            // Parse last donation date if provided
            if (lastDonationDate != null && !lastDonationDate.isEmpty()) {
                donor.setLastDonationDate(LocalDate.parse(lastDonationDate));
            }
            
            donor.setWeight(weight);
            donor.setAvailabilityStatus(availabilityStatus);
            
            // Parse available date if provided
            if (availableDate != null && !availableDate.isEmpty()) {
                donor.setAvailableFromDate(LocalDate.parse(availableDate));
            }
            
            donor.setHealthConditions(healthConditions);
            donor.setEndorsement(endorsement);
            
            // Handle file uploads
            if (nidFile != null && !nidFile.isEmpty()) {
                String nidPath = saveFile(nidFile, "nid", userId);
                donor.setNidFilePath(nidPath);
                donor.setVerified(true); // Auto-verify if NID uploaded
            }
            
            if (healthFile != null && !healthFile.isEmpty()) {
                String healthPath = saveFile(healthFile, "health", userId);
                donor.setHealthCertificatePath(healthPath);
            }
            
            if (donationFile != null && !donationFile.isEmpty()) {
                String donationPath = saveFile(donationFile, "donation", userId);
                donor.setDonationCertificatePath(donationPath);
            }
            
            // Generate unique donor ID
            String donorId = generateDonorId();
            donor.setDonorId(donorId);
            
            // Set registration date
            donor.setRegistrationDate(LocalDateTime.now());
            
            // Set initial donation count
            donor.setDonationCount(0);
            
            // Save donor
            donorRepository.save(donor);
            
            // Update user's blood group if not set
            User user = userRepository.findById(userId).orElse(null);
            if (user != null && (user.getBloodGroup() == null || user.getBloodGroup().isEmpty())) {
                user.setBloodGroup(bloodGroup);
                userRepository.save(user);
            }
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Donor registration successful!",
                "donorId", donorId,
                "verified", donor.isVerified()
            ));
            
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.ok(Map.of(
                "success", false,
                "message", "Registration failed: " + e.getMessage()
            ));
        }
    }

    /**
     * Get donor profile
     */
    @GetMapping("/profile")
    public ResponseEntity<Map<String, Object>> getDonorProfile(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        
        if (userId == null) {
            return ResponseEntity.status(401).body(Map.of("success", false, "message", "Not logged in"));
        }

        Optional<Donor> donorOpt = donorRepository.findByUserId(userId);
        
        if (!donorOpt.isPresent()) {
            return ResponseEntity.ok(Map.of(
                "success", false,
                "message", "No donor profile found"
            ));
        }

        Donor donor = donorOpt.get();
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("donor", formatDonorData(donor));
        
        return ResponseEntity.ok(response);
    }

    /**
     * Update donor availability
     */
    @PutMapping("/availability")
    public ResponseEntity<Map<String, Object>> updateAvailability(
            HttpSession session,
            @RequestBody Map<String, String> data
    ) {
        Long userId = (Long) session.getAttribute("userId");
        
        if (userId == null) {
            return ResponseEntity.status(401).body(Map.of("success", false, "message", "Not logged in"));
        }

        Optional<Donor> donorOpt = donorRepository.findByUserId(userId);
        
        if (!donorOpt.isPresent()) {
            return ResponseEntity.ok(Map.of("success", false, "message", "Donor not found"));
        }

        Donor donor = donorOpt.get();
        donor.setAvailabilityStatus(data.get("status"));
        
        if (data.containsKey("availableDate") && data.get("availableDate") != null) {
            donor.setAvailableFromDate(LocalDate.parse(data.get("availableDate")));
        }
        
        donorRepository.save(donor);
        
        return ResponseEntity.ok(Map.of(
            "success", true,
            "message", "Availability updated successfully"
        ));
    }

    /**
     * Update donor health information
     */
    @PutMapping("/health")
    public ResponseEntity<Map<String, Object>> updateHealthInfo(
            HttpSession session,
            @RequestBody Map<String, Object> data
    ) {
        Long userId = (Long) session.getAttribute("userId");
        
        if (userId == null) {
            return ResponseEntity.status(401).body(Map.of("success", false, "message", "Not logged in"));
        }

        Optional<Donor> donorOpt = donorRepository.findByUserId(userId);
        
        if (!donorOpt.isPresent()) {
            return ResponseEntity.ok(Map.of("success", false, "message", "Donor not found"));
        }

        Donor donor = donorOpt.get();
        
        if (data.containsKey("weight")) {
            donor.setWeight(Integer.parseInt(data.get("weight").toString()));
        }
        
        if (data.containsKey("healthConditions")) {
            donor.setHealthConditions(data.get("healthConditions").toString());
        }
        
        if (data.containsKey("lastDonationDate")) {
            String dateStr = data.get("lastDonationDate").toString();
            if (dateStr != null && !dateStr.isEmpty()) {
                donor.setLastDonationDate(LocalDate.parse(dateStr));
            }
        }
        
        donorRepository.save(donor);
        
        return ResponseEntity.ok(Map.of(
            "success", true,
            "message", "Health information updated successfully"
        ));
    }

    /**
     * Get donor statistics
     */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getDonorStats(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        
        if (userId == null) {
            return ResponseEntity.status(401).body(Map.of("success", false, "message", "Not logged in"));
        }

        Optional<Donor> donorOpt = donorRepository.findByUserId(userId);
        
        if (!donorOpt.isPresent()) {
            return ResponseEntity.ok(Map.of(
                "success", false,
                "message", "Donor not found"
            ));
        }

        Donor donor = donorOpt.get();
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("donationCount", donor.getDonationCount() != null ? donor.getDonationCount() : 0);
        stats.put("livesSaved", (donor.getDonationCount() != null ? donor.getDonationCount() : 0) * 3); // Each donation saves 3 lives
        stats.put("bloodDonated", String.format("%.1f L", (donor.getDonationCount() != null ? donor.getDonationCount() : 0) * 0.45)); // 450ml per donation
        stats.put("verified", donor.isVerified());
        stats.put("registrationDate", donor.getRegistrationDate());
        stats.put("lastDonationDate", donor.getLastDonationDate());
        
        // Calculate next eligible donation date
        if (donor.getLastDonationDate() != null) {
            LocalDate nextEligible = donor.getLastDonationDate().plusMonths(3);
            stats.put("nextEligibleDate", nextEligible);
            stats.put("canDonateNow", LocalDate.now().isAfter(nextEligible) || LocalDate.now().isEqual(nextEligible));
        } else {
            stats.put("canDonateNow", true);
        }
        
        return ResponseEntity.ok(Map.of(
            "success", true,
            "stats", stats
        ));
    }

    /**
     * Helper: Save uploaded file
     */
    private String saveFile(MultipartFile file, String type, Long userId) throws Exception {
        // Create upload directory if not exists
        File uploadDir = new File(UPLOAD_DIR);
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }

        // Generate unique filename
        String originalFilename = file.getOriginalFilename();
        String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        String filename = type + "_" + userId + "_" + System.currentTimeMillis() + extension;
        
        // Save file
        Path filePath = Paths.get(UPLOAD_DIR + filename);
        Files.write(filePath, file.getBytes());
        
        return "/uploads/donor-documents/" + filename;
    }

    /**
     * Helper: Generate unique donor ID
     */
    private String generateDonorId() {
        String year = String.valueOf(LocalDate.now().getYear());
        String randomPart = String.format("%04d", new Random().nextInt(10000));
        return "DONOR-" + year + "-" + randomPart;
    }

    /**
     * Helper: Format donor data for response
     */
    private Map<String, Object> formatDonorData(Donor donor) {
        Map<String, Object> data = new HashMap<>();
        data.put("donorId", donor.getDonorId());
        data.put("fullName", donor.getFullName());
        data.put("phone", donor.getPhone());
        data.put("email", donor.getEmail());
        data.put("dateOfBirth", donor.getDateOfBirth());
        data.put("bloodGroup", donor.getBloodGroup());
        data.put("district", donor.getDistrict());
        data.put("thana", donor.getThana());
        data.put("address", donor.getAddress());
        data.put("preferredDonationArea", donor.getPreferredDonationArea());
        data.put("lastDonationDate", donor.getLastDonationDate());
        data.put("weight", donor.getWeight());
        data.put("availabilityStatus", donor.getAvailabilityStatus());
        data.put("availableFromDate", donor.getAvailableFromDate());
        data.put("healthConditions", donor.getHealthConditions());
        data.put("verified", donor.isVerified());
        data.put("donationCount", donor.getDonationCount());
        data.put("registrationDate", donor.getRegistrationDate());
        return data;
    }
}

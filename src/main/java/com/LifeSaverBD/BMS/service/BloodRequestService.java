package com.LifeSaverBD.BMS.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.LifeSaverBD.BMS.entity.BloodRequest;
import com.LifeSaverBD.BMS.entity.User;
import com.LifeSaverBD.BMS.repository.BloodRequestRepository;
import com.LifeSaverBD.BMS.repository.UserRepository;

@Service
public class BloodRequestService {

    @Autowired
    private BloodRequestRepository bloodRequestRepository;

    @Autowired
    private UserRepository userRepository;

    private static final String UPLOAD_DIR = "src/main/resources/static/uploads/blood-requests/";

    public BloodRequest createBloodRequest(BloodRequest bloodRequest, MultipartFile attachment, Long userId) {
        // Get user from userId (session-based authentication)
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        bloodRequest.setUser(user);

        // Handle file upload
        if (attachment != null && !attachment.isEmpty()) {
            try {
                String fileName = saveFile(attachment);
                bloodRequest.setAttachmentPath(fileName);
            } catch (IOException e) {
                throw new RuntimeException("Failed to save attachment", e);
            }
        }

        // Set default values
        if (bloodRequest.getStatus() == null) {
            bloodRequest.setStatus(BloodRequest.RequestStatus.PENDING);
        }

        if (bloodRequest.getViewCount() == null) {
            bloodRequest.setViewCount(0);
        }

        if (bloodRequest.getInterestedCount() == null) {
            bloodRequest.setInterestedCount(0);
        }

        // Set location if not provided
        if (bloodRequest.getLocation() == null || bloodRequest.getLocation().isEmpty()) {
            bloodRequest.setLocation(bloodRequest.getHospitalAddress());
        }

        return bloodRequestRepository.save(bloodRequest);
    }

    public BloodRequest updateBloodRequest(Long id, BloodRequest updatedRequest) {
        BloodRequest existing = bloodRequestRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Blood request not found"));

        // Update fields
        existing.setPatientName(updatedRequest.getPatientName());
        existing.setContactNumber(updatedRequest.getContactNumber());
        existing.setAlternativeContact(updatedRequest.getAlternativeContact());
        existing.setBloodGroup(updatedRequest.getBloodGroup());
        existing.setUnitsRequired(updatedRequest.getUnitsRequired());
        existing.setRequiredDate(updatedRequest.getRequiredDate());
        existing.setHospitalName(updatedRequest.getHospitalName());
        existing.setHospitalAddress(updatedRequest.getHospitalAddress());
        existing.setReason(updatedRequest.getReason());
        existing.setUrgencyLevel(updatedRequest.getUrgencyLevel());
        existing.setPrivacy(updatedRequest.getPrivacy());

        return bloodRequestRepository.save(existing);
    }

    public void deleteBloodRequest(Long id) {
        bloodRequestRepository.deleteById(id);
    }

    public BloodRequest getBloodRequestById(Long id) {
        BloodRequest request = bloodRequestRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Blood request not found"));

        // Increment view count
        request.setViewCount(request.getViewCount() + 1);
        bloodRequestRepository.save(request);

        return request;
    }

    public List<BloodRequest> getAllBloodRequests() {
        return bloodRequestRepository.findAll();
    }

    public List<BloodRequest> getMyBloodRequests() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated()) {
            String email = auth.getName();
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("User not found"));
            return bloodRequestRepository.findByUserOrderByCreatedAtDesc(user);
        }
        return List.of();
    }

    // Get my blood requests by userId (session-based)
    public List<BloodRequest> getMyBloodRequestsByUserId(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return bloodRequestRepository.findByUserOrderByCreatedAtDesc(user);
    }

    public List<BloodRequest> getBloodRequestsByStatus(BloodRequest.RequestStatus status) {
        return bloodRequestRepository.findByStatusOrderByCreatedAtDesc(status);
    }

    public List<BloodRequest> getBloodRequestsByBloodGroup(String bloodGroup) {
        return bloodRequestRepository.findByBloodGroupOrderByCreatedAtDesc(bloodGroup);
    }

    public BloodRequest updateStatus(Long id, BloodRequest.RequestStatus status) {
        BloodRequest request = bloodRequestRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Blood request not found"));
        request.setStatus(status);
        return bloodRequestRepository.save(request);
    }

    public BloodRequest incrementInterestedCount(Long id) {
        BloodRequest request = bloodRequestRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Blood request not found"));
        request.setInterestedCount(request.getInterestedCount() + 1);
        return bloodRequestRepository.save(request);
    }

    public List<BloodRequest> getRecentRequests() {
        return bloodRequestRepository.findRecentPendingRequests();
    }

    public Long getActiveRequestsCount() {
        return bloodRequestRepository.countByIsFulfilledFalse();
    }

    // Get all requests (for feed)
    public List<BloodRequest> getAllRequests() {
        return bloodRequestRepository.findAllByOrderByCreatedAtDesc();
    }

    // Advanced filtering method
    public List<BloodRequest> getFilteredRequests(String bloodGroup, String urgencyLevel,
            String status, String city, String area, String searchTerm) {

        // If search term is provided, use search query
        if (searchTerm != null && !searchTerm.trim().isEmpty()) {
            return bloodRequestRepository.searchByPatientOrHospital(searchTerm.trim());
        }

        // Build query based on filters
        if (bloodGroup != null && !bloodGroup.isEmpty() && status != null && !status.isEmpty()) {
            BloodRequest.RequestStatus requestStatus = BloodRequest.RequestStatus.valueOf(status);
            return bloodRequestRepository.findByBloodGroupAndStatusOrderByCreatedAtDesc(bloodGroup, requestStatus);
        }

        if (urgencyLevel != null && !urgencyLevel.isEmpty() && status != null && !status.isEmpty()) {
            BloodRequest.RequestStatus requestStatus = BloodRequest.RequestStatus.valueOf(status);
            return bloodRequestRepository.findByStatusAndUrgencyLevel(requestStatus, urgencyLevel);
        }

        if (bloodGroup != null && !bloodGroup.isEmpty()) {
            return bloodRequestRepository.findByBloodGroupOrderByCreatedAtDesc(bloodGroup);
        }

        if (urgencyLevel != null && !urgencyLevel.isEmpty()) {
            return bloodRequestRepository.findByUrgencyLevelOrderByCreatedAtDesc(urgencyLevel);
        }

        if (status != null && !status.isEmpty()) {
            BloodRequest.RequestStatus requestStatus = BloodRequest.RequestStatus.valueOf(status);
            return bloodRequestRepository.findByStatusOrderByCreatedAtDesc(requestStatus);
        }

        if (city != null && !city.isEmpty()) {
            return bloodRequestRepository.findByCityOrderByCreatedAtDesc(city);
        }

        if (area != null && !area.isEmpty()) {
            return bloodRequestRepository.findByAreaOrderByCreatedAtDesc(area);
        }

        // Return all if no specific filter
        return bloodRequestRepository.findAllByOrderByCreatedAtDesc();
    }

    // Get statistics
    public Long getTotalRequestsCount() {
        return bloodRequestRepository.count();
    }

    public Long getPendingRequestsCount() {
        return bloodRequestRepository.countByStatus(BloodRequest.RequestStatus.PENDING);
    }

    public Long getCompletedRequestsCount() {
        return bloodRequestRepository.countByStatus(BloodRequest.RequestStatus.FULFILLED);
    }

    public Long getInProgressRequestsCount() {
        return bloodRequestRepository.countByStatus(BloodRequest.RequestStatus.IN_PROGRESS);
    }

    // Get urgent pending requests (AI recommendations)
    public List<BloodRequest> getUrgentPendingRequests() {
        return bloodRequestRepository.findByUrgencyLevelAndStatusOrderByCreatedAtDesc(
                "EMERGENCY", BloodRequest.RequestStatus.PENDING);
    }

    // Get recommendations by user blood group
    public List<BloodRequest> getRecommendationsByBloodGroup(String bloodGroup) {
        if (bloodGroup == null || bloodGroup.isEmpty()) {
            return bloodRequestRepository.findByUrgencyLevelAndStatusOrderByCreatedAtDesc(
                    "EMERGENCY", BloodRequest.RequestStatus.PENDING);
        }
        return bloodRequestRepository.findByBloodGroupAndStatusOrderByCreatedAtDesc(
                bloodGroup, BloodRequest.RequestStatus.PENDING);
    }

    // Increment view count
    public void incrementViewCount(Long id) {
        BloodRequest request = bloodRequestRepository.findById(id).orElse(null);
        if (request != null) {
            request.setViewCount((request.getViewCount() != null ? request.getViewCount() : 0) + 1);
            bloodRequestRepository.save(request);
        }
    }

    // Get requests by user ID
    public List<BloodRequest> getRequestsByUserId(Long userId) {
        return bloodRequestRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    private String saveFile(MultipartFile file) throws IOException {
        // Create upload directory if not exists
        Path uploadPath = Paths.get(UPLOAD_DIR);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        // Generate unique filename
        String originalFilename = file.getOriginalFilename();
        String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        String fileName = UUID.randomUUID().toString() + extension;

        // Save file
        Path filePath = uploadPath.resolve(fileName);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        return fileName;
    }
}

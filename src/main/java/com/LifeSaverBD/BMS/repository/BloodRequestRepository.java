package com.LifeSaverBD.BMS.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.LifeSaverBD.BMS.entity.BloodRequest;
import com.LifeSaverBD.BMS.entity.User;

@Repository
public interface BloodRequestRepository extends JpaRepository<BloodRequest, Long> {
    
    // Find requests by user
    List<BloodRequest> findByUserIdOrderByCreatedAtDesc(Long userId);
    
    // Find requests by User entity
    List<BloodRequest> findByUserOrderByCreatedAtDesc(User user);
    
    // Find requests by User and status using enum
    List<BloodRequest> findByUserAndStatusOrderByCreatedAtDesc(User user, BloodRequest.RequestStatus status);
    
    // Count requests by User and status using enum
    Long countByUserAndStatus(User user, BloodRequest.RequestStatus status);
    
    // Find requests by hospital
    List<BloodRequest> findByHospitalIdOrderByCreatedAtDesc(Long hospitalId);
    
    // Find requests by organization
    List<BloodRequest> findByOrganizationIdOrderByCreatedAtDesc(Long organizationId);
    
    // Find by blood group
    List<BloodRequest> findByBloodGroupOrderByCreatedAtDesc(String bloodGroup);
    
    // Find urgent requests
    List<BloodRequest> findByIsUrgentTrueOrderByCreatedAtDesc();
    
    // Find by status
    List<BloodRequest> findByStatusOrderByCreatedAtDesc(BloodRequest.RequestStatus status);
    
    // Find recent requests (for home page)
    @Query("SELECT br FROM BloodRequest br WHERE br.status = 'PENDING' ORDER BY br.createdAt DESC")
    List<BloodRequest> findRecentPendingRequests();
    
    // Count unfulfilled requests (for HomeService)
    @Query("SELECT COUNT(br) FROM BloodRequest br WHERE br.status = 'PENDING'")
    Long countByIsFulfilledFalse();
    
    // Find top 8 unfulfilled requests (for HomeService)
    @Query("SELECT br FROM BloodRequest br WHERE br.status = 'PENDING' ORDER BY br.createdAt DESC LIMIT 8")
    List<BloodRequest> findTop8ByIsFulfilledFalseOrderByCreatedAtDesc();
    
    // Find by blood group and status
    List<BloodRequest> findByBloodGroupAndStatusOrderByCreatedAtDesc(String bloodGroup, BloodRequest.RequestStatus status);
    
    // Find by urgency level
    List<BloodRequest> findByUrgencyLevelOrderByCreatedAtDesc(String urgencyLevel);
    
    // Find by urgency level and status
    List<BloodRequest> findByUrgencyLevelAndStatusOrderByCreatedAtDesc(String urgencyLevel, BloodRequest.RequestStatus status);
    
    // Find by city
    List<BloodRequest> findByCityOrderByCreatedAtDesc(String city);
    
    // Find by area
    List<BloodRequest> findByAreaOrderByCreatedAtDesc(String area);
    
    // Find by city and blood group
    List<BloodRequest> findByCityAndBloodGroupOrderByCreatedAtDesc(String city, String bloodGroup);
    
    // Count by status
    Long countByStatus(BloodRequest.RequestStatus status);
    
    // Find all ordered by created date descending
    List<BloodRequest> findAllByOrderByCreatedAtDesc();
    
    // Find by status and urgency
    @Query("SELECT br FROM BloodRequest br WHERE br.status = ?1 AND br.urgencyLevel = ?2 ORDER BY br.createdAt DESC")
    List<BloodRequest> findByStatusAndUrgencyLevel(BloodRequest.RequestStatus status, String urgencyLevel);
    
    // Search by patient name or hospital name
    @Query("SELECT br FROM BloodRequest br WHERE LOWER(br.patientName) LIKE LOWER(CONCAT('%', ?1, '%')) OR LOWER(br.hospitalName) LIKE LOWER(CONCAT('%', ?1, '%')) ORDER BY br.createdAt DESC")
    List<BloodRequest> searchByPatientOrHospital(String searchTerm);
}

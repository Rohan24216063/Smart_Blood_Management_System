package com.LifeSaverBD.BMS.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.LifeSaverBD.BMS.entity.DonationHistory;

@Repository
public interface DonationHistoryRepository extends JpaRepository<DonationHistory, Long> {

    // Find all donations by hospital
    List<DonationHistory> findByHospitalIdOrderByDonationDateDesc(Long hospitalId);

    // Find by blood group
    List<DonationHistory> findByHospitalIdAndDonorBloodGroupOrderByDonationDateDesc(Long hospitalId, String bloodGroup);

    // Find by donor
    List<DonationHistory> findByHospitalIdAndDonorIdAndDonorTypeOrderByDonationDateDesc(
            Long hospitalId, Long donorId, String donorType);

    // Find all donations by a specific user (donor)
    List<DonationHistory> findByDonorIdAndDonorTypeOrderByDonationDateDesc(Long donorId, String donorType);

    // Count total donations by a specific user
    Long countByDonorIdAndDonorType(Long donorId, String donorType);

    // Find by date range
    List<DonationHistory> findByHospitalIdAndDonationDateBetweenOrderByDonationDateDesc(
            Long hospitalId, LocalDate startDate, LocalDate endDate);

    // Find by processing status
    List<DonationHistory> findByHospitalIdAndProcessingStatusOrderByDonationDateDesc(
            Long hospitalId, String processingStatus);

    // Count total donations
    Long countByHospitalId(Long hospitalId);

    // Count by blood group
    Long countByHospitalIdAndDonorBloodGroup(Long hospitalId, String bloodGroup);

    // Count this month
    @Query("SELECT COUNT(dh) FROM DonationHistory dh WHERE dh.hospitalId = :hospitalId "
            + "AND MONTH(dh.donationDate) = MONTH(CURRENT_DATE) "
            + "AND YEAR(dh.donationDate) = YEAR(CURRENT_DATE)")
    Long countThisMonth(@Param("hospitalId") Long hospitalId);

    // Count this year
    @Query("SELECT COUNT(dh) FROM DonationHistory dh WHERE dh.hospitalId = :hospitalId "
            + "AND YEAR(dh.donationDate) = YEAR(CURRENT_DATE)")
    Long countThisYear(@Param("hospitalId") Long hospitalId);

    // Total units collected
    @Query("SELECT COALESCE(SUM(dh.unitsCollected), 0) FROM DonationHistory dh WHERE dh.hospitalId = :hospitalId")
    Long sumUnitsCollected(@Param("hospitalId") Long hospitalId);

    // Recent donations (last 10)
    List<DonationHistory> findTop10ByHospitalIdOrderByCreatedAtDesc(Long hospitalId);

    // Search by donor name or phone
    @Query("SELECT dh FROM DonationHistory dh WHERE dh.hospitalId = :hospitalId "
            + "AND (LOWER(dh.donorName) LIKE LOWER(CONCAT('%', :search, '%')) "
            + "OR dh.donorPhone LIKE CONCAT('%', :search, '%')) "
            + "ORDER BY dh.donationDate DESC")
    List<DonationHistory> searchDonations(@Param("hospitalId") Long hospitalId, @Param("search") String search);

    // Advanced filter
    @Query("SELECT dh FROM DonationHistory dh WHERE dh.hospitalId = :hospitalId "
            + "AND (:bloodGroup IS NULL OR dh.donorBloodGroup = :bloodGroup) "
            + "AND (:startDate IS NULL OR dh.donationDate >= :startDate) "
            + "AND (:endDate IS NULL OR dh.donationDate <= :endDate) "
            + "AND (:status IS NULL OR dh.processingStatus = :status) "
            + "AND (:donorType IS NULL OR dh.donorType = :donorType) "
            + "ORDER BY dh.donationDate DESC")
    List<DonationHistory> filterDonations(
            @Param("hospitalId") Long hospitalId,
            @Param("bloodGroup") String bloodGroup,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("status") String status,
            @Param("donorType") String donorType
    );
}

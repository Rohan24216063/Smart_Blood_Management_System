package com.LifeSaverBD.BMS.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.LifeSaverBD.BMS.entity.OrganizationDonor;

@Repository
public interface OrganizationDonorRepository extends JpaRepository<OrganizationDonor, Long> {

    // Find by organization
    List<OrganizationDonor> findByOrganizationIdOrderByRegisteredAtDesc(Long organizationId);

    // Find by donor ID
    Optional<OrganizationDonor> findByDonorId(String donorId);

    // Check if donor exists
    boolean existsByDonorId(String donorId);

    boolean existsByPhoneNumber(String phoneNumber);

    // Find by blood group
    List<OrganizationDonor> findByOrganizationIdAndBloodGroupOrderByRegisteredAtDesc(
            Long organizationId, String bloodGroup);

    // Find active donors
    List<OrganizationDonor> findByOrganizationIdAndIsActiveTrueOrderByRegisteredAtDesc(Long organizationId);

    // Find verified donors
    List<OrganizationDonor> findByOrganizationIdAndIsVerifiedTrueOrderByRegisteredAtDesc(Long organizationId);

    // Count donors
    long countByOrganizationId(Long organizationId);

    long countByOrganizationIdAndIsActiveTrue(Long organizationId);

    long countByOrganizationIdAndIsVerifiedTrue(Long organizationId);

    long countByOrganizationIdAndBloodGroup(Long organizationId, String bloodGroup);

    // Search donors
    @Query("SELECT d FROM OrganizationDonor d WHERE d.organizationId = :organizationId "
            + "AND (LOWER(d.fullName) LIKE LOWER(CONCAT('%', :keyword, '%')) "
            + "OR LOWER(d.phoneNumber) LIKE LOWER(CONCAT('%', :keyword, '%')) "
            + "OR LOWER(d.email) LIKE LOWER(CONCAT('%', :keyword, '%')) "
            + "OR LOWER(d.donorId) LIKE LOWER(CONCAT('%', :keyword, '%')) "
            + "OR LOWER(d.bloodGroup) LIKE LOWER(CONCAT('%', :keyword, '%'))) "
            + "ORDER BY d.registeredAt DESC")
    List<OrganizationDonor> searchDonors(@Param("organizationId") Long organizationId,
            @Param("keyword") String keyword);

    // Find available donors
    @Query("SELECT d FROM OrganizationDonor d WHERE d.organizationId = :organizationId "
            + "AND d.isActive = true "
            + "AND d.availabilityStatus = 'available' "
            + "ORDER BY d.registeredAt DESC")
    List<OrganizationDonor> findAvailableDonors(@Param("organizationId") Long organizationId);

    // Get total donations count
    @Query("SELECT SUM(d.totalDonations) FROM OrganizationDonor d WHERE d.organizationId = :organizationId")
    Long getTotalDonationsCount(@Param("organizationId") Long organizationId);

    // Find by district
    List<OrganizationDonor> findByOrganizationIdAndDistrictOrderByRegisteredAtDesc(
            Long organizationId, String district);

    // Find by availability status
    List<OrganizationDonor> findByOrganizationIdAndAvailabilityStatusOrderByRegisteredAtDesc(
            Long organizationId, String availabilityStatus);

    // Advanced search with filters
    @Query("SELECT d FROM OrganizationDonor d WHERE d.organizationId = :organizationId "
            + "AND (:bloodGroup IS NULL OR d.bloodGroup = :bloodGroup) "
            + "AND (:district IS NULL OR d.district = :district) "
            + "AND (:availabilityStatus IS NULL OR d.availabilityStatus = :availabilityStatus) "
            + "AND (:isVerified IS NULL OR d.isVerified = :isVerified) "
            + "AND (:isActive IS NULL OR d.isActive = :isActive) "
            + "ORDER BY d.registeredAt DESC")
    List<OrganizationDonor> searchWithFilters(
            @Param("organizationId") Long organizationId,
            @Param("bloodGroup") String bloodGroup,
            @Param("district") String district,
            @Param("availabilityStatus") String availabilityStatus,
            @Param("isVerified") Boolean isVerified,
            @Param("isActive") Boolean isActive);
}

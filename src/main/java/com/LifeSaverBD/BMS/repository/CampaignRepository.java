package com.LifeSaverBD.BMS.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.LifeSaverBD.BMS.entity.Campaign;

@Repository
public interface CampaignRepository extends JpaRepository<Campaign, Long> {

    // Find all campaigns by hospital
    List<Campaign> findByHospitalIdOrderByCampaignDateDesc(Long hospitalId);

    // Find campaigns by status
    List<Campaign> findByHospitalIdAndStatusOrderByCampaignDateDesc(Long hospitalId, String status);

    // Find upcoming campaigns
    @Query("SELECT c FROM Campaign c WHERE c.hospitalId = :hospitalId AND c.campaignDate >= :today AND c.status = 'UPCOMING' ORDER BY c.campaignDate ASC")
    List<Campaign> findUpcomingCampaigns(@Param("hospitalId") Long hospitalId, @Param("today") LocalDate today);

    // Find ongoing campaigns
    @Query("SELECT c FROM Campaign c WHERE c.hospitalId = :hospitalId AND c.campaignDate = :today AND c.status = 'ONGOING' ORDER BY c.startTime ASC")
    List<Campaign> findOngoingCampaigns(@Param("hospitalId") Long hospitalId, @Param("today") LocalDate today);

    // Find completed campaigns
    @Query("SELECT c FROM Campaign c WHERE c.hospitalId = :hospitalId AND c.status = 'COMPLETED' ORDER BY c.campaignDate DESC")
    List<Campaign> findCompletedCampaigns(@Param("hospitalId") Long hospitalId);

    // Count campaigns by status
    long countByHospitalIdAndStatus(Long hospitalId, String status);

    // Count total campaigns
    long countByHospitalId(Long hospitalId);

    // Find campaigns by date range
    @Query("SELECT c FROM Campaign c WHERE c.hospitalId = :hospitalId AND c.campaignDate BETWEEN :startDate AND :endDate ORDER BY c.campaignDate DESC")
    List<Campaign> findByDateRange(@Param("hospitalId") Long hospitalId, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    // Search campaigns
    @Query("SELECT c FROM Campaign c WHERE c.hospitalId = :hospitalId AND (LOWER(c.campaignName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(c.venue) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(c.city) LIKE LOWER(CONCAT('%', :keyword, '%'))) ORDER BY c.campaignDate DESC")
    List<Campaign> searchCampaigns(@Param("hospitalId") Long hospitalId, @Param("keyword") String keyword);

    // Statistics - Total donors from all campaigns
    @Query("SELECT COALESCE(SUM(c.actualDonors), 0) FROM Campaign c WHERE c.hospitalId = :hospitalId AND c.status = 'COMPLETED'")
    Integer getTotalDonorsFromCampaigns(@Param("hospitalId") Long hospitalId);

    // Statistics - Total units collected from all campaigns
    @Query("SELECT COALESCE(SUM(c.actualUnitsCollected), 0) FROM Campaign c WHERE c.hospitalId = :hospitalId AND c.status = 'COMPLETED'")
    Integer getTotalUnitsFromCampaigns(@Param("hospitalId") Long hospitalId);

    // Find public campaigns for users to view
    @Query("SELECT c FROM Campaign c WHERE c.isPublic = true AND c.campaignDate >= :today AND c.status IN ('UPCOMING', 'ONGOING') ORDER BY c.campaignDate ASC")
    List<Campaign> findPublicUpcomingCampaigns(@Param("today") LocalDate today);

    // Find featured campaigns
    @Query("SELECT c FROM Campaign c WHERE c.isFeatured = true AND c.campaignDate >= :today AND c.status IN ('UPCOMING', 'ONGOING') ORDER BY c.campaignDate ASC LIMIT 5")
    List<Campaign> findFeaturedCampaigns(@Param("today") LocalDate today);

    // ========== ORGANIZATION METHODS ==========
    // Find all campaigns by organization
    List<Campaign> findByOrganizationIdOrderByCampaignDateDesc(Long organizationId);

    // Find campaigns by organization and status
    List<Campaign> findByOrganizationIdAndStatusOrderByCampaignDateDesc(Long organizationId, String status);

    // Count total campaigns by organization
    long countByOrganizationId(Long organizationId);

    // Count campaigns by organization and status
    long countByOrganizationIdAndStatus(Long organizationId, String status);

    // Search campaigns by organization
    @Query("SELECT c FROM Campaign c WHERE c.organizationId = :organizationId AND (LOWER(c.campaignName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(c.venue) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(c.city) LIKE LOWER(CONCAT('%', :keyword, '%'))) ORDER BY c.campaignDate DESC")
    List<Campaign> searchOrganizationCampaigns(@Param("organizationId") Long organizationId, @Param("keyword") String keyword);

    // Statistics - Total donors from organization campaigns
    @Query("SELECT COALESCE(SUM(c.actualDonors), 0) FROM Campaign c WHERE c.organizationId = :organizationId AND c.status = 'COMPLETED'")
    Integer getTotalDonorsFromOrganizationCampaigns(@Param("organizationId") Long organizationId);

    // Statistics - Total units from organization campaigns
    @Query("SELECT COALESCE(SUM(c.actualUnitsCollected), 0) FROM Campaign c WHERE c.organizationId = :organizationId AND c.status = 'COMPLETED'")
    Integer getTotalUnitsFromOrganizationCampaigns(@Param("organizationId") Long organizationId);
}

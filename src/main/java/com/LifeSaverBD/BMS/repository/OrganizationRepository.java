package com.LifeSaverBD.BMS.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.LifeSaverBD.BMS.entity.Organization;

@Repository
public interface OrganizationRepository extends JpaRepository<Organization, Long> {
    Optional<Organization> findByOrganizationEmail(String organizationEmail);
    boolean existsByOrganizationEmail(String organizationEmail);
    
    // Find all active organizations ordered by name
    @Query("SELECT o FROM Organization o WHERE o.status = 'ACTIVE' AND o.enabled = true ORDER BY o.organizationName ASC")
    List<Organization> findAllActiveOrganizations();
    
    // Find organizations by type
    @Query("SELECT o FROM Organization o WHERE o.organizationType = :type AND o.status = 'ACTIVE' AND o.enabled = true ORDER BY o.organizationName ASC")
    List<Organization> findByOrganizationType(@Param("type") String type);
    
    // Find organizations by location
    @Query("SELECT o FROM Organization o WHERE o.district = :district AND o.status = 'ACTIVE' AND o.enabled = true ORDER BY o.organizationName ASC")
    List<Organization> findByDistrict(@Param("district") String district);
    
    @Query("SELECT o FROM Organization o WHERE o.city = :city AND o.status = 'ACTIVE' AND o.enabled = true ORDER BY o.organizationName ASC")
    List<Organization> findByCity(@Param("city") String city);
    
    // Find featured organizations
    @Query("SELECT o FROM Organization o WHERE o.isFeatured = true AND o.status = 'ACTIVE' AND o.enabled = true ORDER BY o.membersCount DESC")
    List<Organization> findFeaturedOrganizations();
    
    // Find verified organizations
    @Query("SELECT o FROM Organization o WHERE o.isVerified = true AND o.status = 'ACTIVE' AND o.enabled = true ORDER BY o.membersCount DESC")
    List<Organization> findVerifiedOrganizations();
    
    // Find organizations with active campaigns
    @Query("SELECT o FROM Organization o WHERE o.activeCampaignsCount > 0 AND o.status = 'ACTIVE' AND o.enabled = true ORDER BY o.activeCampaignsCount DESC")
    List<Organization> findOrganizationsWithActiveCampaigns();
    
    // Search organizations by keyword
    @Query("SELECT o FROM Organization o WHERE o.status = 'ACTIVE' AND o.enabled = true AND " +
           "(LOWER(o.organizationName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(o.description) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(o.mission) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    List<Organization> searchOrganizations(@Param("keyword") String keyword);
    
    // Find top organizations by members
    @Query("SELECT o FROM Organization o WHERE o.status = 'ACTIVE' AND o.enabled = true ORDER BY o.membersCount DESC")
    List<Organization> findTopOrganizationsByMembers();
    
    // Find top organizations by donations
    @Query("SELECT o FROM Organization o WHERE o.status = 'ACTIVE' AND o.enabled = true ORDER BY o.totalDonations DESC")
    List<Organization> findTopOrganizationsByDonations();
    
    // Count organizations by type
    @Query("SELECT COUNT(o) FROM Organization o WHERE o.organizationType = :type AND o.status = 'ACTIVE' AND o.enabled = true")
    Long countByOrganizationType(@Param("type") String type);
    
    // Count total active organizations
    @Query("SELECT COUNT(o) FROM Organization o WHERE o.status = 'ACTIVE' AND o.enabled = true")
    Long countActiveOrganizations();
    
    // Count total members across all organizations
    @Query("SELECT SUM(o.membersCount) FROM Organization o WHERE o.status = 'ACTIVE' AND o.enabled = true")
    Long countTotalMembers();
    
    // Filter organizations by multiple criteria
    @Query("SELECT o FROM Organization o WHERE o.status = 'ACTIVE' AND o.enabled = true " +
           "AND (:type IS NULL OR o.organizationType = :type) " +
           "AND (:district IS NULL OR o.district = :district) " +
           "AND (:hasActiveCampaigns IS NULL OR " +
           "    (:hasActiveCampaigns = true AND o.activeCampaignsCount > 0) OR " +
           "    (:hasActiveCampaigns = false)) " +
           "ORDER BY o.organizationName ASC")
    List<Organization> findByFilters(@Param("type") String type, 
                                     @Param("district") String district,
                                     @Param("hasActiveCampaigns") Boolean hasActiveCampaigns);
}

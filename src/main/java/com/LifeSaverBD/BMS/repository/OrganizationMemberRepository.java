package com.LifeSaverBD.BMS.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.LifeSaverBD.BMS.entity.Organization;
import com.LifeSaverBD.BMS.entity.OrganizationMember;
import com.LifeSaverBD.BMS.entity.User;

@Repository
public interface OrganizationMemberRepository extends JpaRepository<OrganizationMember, Long> {
    
    // Find all memberships for a user
    @Query("SELECT om FROM OrganizationMember om WHERE om.user = :user ORDER BY om.createdAt DESC")
    List<OrganizationMember> findByUser(@Param("user") User user);
    
    // Find active memberships for a user
    @Query("SELECT om FROM OrganizationMember om WHERE om.user = :user AND om.membershipStatus = 'ACTIVE' ORDER BY om.joinedAt DESC")
    List<OrganizationMember> findActiveByUser(@Param("user") User user);
    
    // Find all members of an organization
    @Query("SELECT om FROM OrganizationMember om WHERE om.organization = :organization ORDER BY om.joinedAt DESC")
    List<OrganizationMember> findByOrganization(@Param("organization") Organization organization);
    
    // Find active members of an organization
    @Query("SELECT om FROM OrganizationMember om WHERE om.organization = :organization AND om.membershipStatus = 'ACTIVE' ORDER BY om.joinedAt DESC")
    List<OrganizationMember> findActiveByOrganization(@Param("organization") Organization organization);
    
    // Find pending requests for an organization
    @Query("SELECT om FROM OrganizationMember om WHERE om.organization = :organization AND om.membershipStatus = 'PENDING' ORDER BY om.createdAt ASC")
    List<OrganizationMember> findPendingByOrganization(@Param("organization") Organization organization);
    
    // Check if user is already a member
    @Query("SELECT om FROM OrganizationMember om WHERE om.user = :user AND om.organization = :organization")
    Optional<OrganizationMember> findByUserAndOrganization(@Param("user") User user, @Param("organization") Organization organization);
    
    // Find top contributors in an organization
    @Query("SELECT om FROM OrganizationMember om WHERE om.organization = :organization AND om.membershipStatus = 'ACTIVE' ORDER BY om.recognitionPoints DESC")
    List<OrganizationMember> findTopContributors(@Param("organization") Organization organization);
    
    // Find members by status
    @Query("SELECT om FROM OrganizationMember om WHERE om.organization = :organization AND om.membershipStatus = :status ORDER BY om.createdAt DESC")
    List<OrganizationMember> findByOrganizationAndStatus(@Param("organization") Organization organization, @Param("status") String status);
    
    // Count active members
    @Query("SELECT COUNT(om) FROM OrganizationMember om WHERE om.organization = :organization AND om.membershipStatus = 'ACTIVE'")
    Long countActiveMembers(@Param("organization") Organization organization);
    
    // Count pending requests
    @Query("SELECT COUNT(om) FROM OrganizationMember om WHERE om.organization = :organization AND om.membershipStatus = 'PENDING'")
    Long countPendingRequests(@Param("organization") Organization organization);
    
    // Find user's membership in specific organization
    @Query("SELECT om FROM OrganizationMember om WHERE om.user.id = :userId AND om.organization.id = :orgId")
    Optional<OrganizationMember> findByUserIdAndOrganizationId(@Param("userId") Long userId, @Param("orgId") Long orgId);
    
    // Get member statistics for dashboard
    @Query("SELECT om FROM OrganizationMember om WHERE om.user = :user AND om.organization = :organization AND om.membershipStatus = 'ACTIVE'")
    Optional<OrganizationMember> findActiveMembership(@Param("user") User user, @Param("organization") Organization organization);
}

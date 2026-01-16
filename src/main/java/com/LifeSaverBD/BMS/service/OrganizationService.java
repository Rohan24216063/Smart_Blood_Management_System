package com.LifeSaverBD.BMS.service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.LifeSaverBD.BMS.entity.Organization;
import com.LifeSaverBD.BMS.entity.OrganizationMember;
import com.LifeSaverBD.BMS.entity.User;
import com.LifeSaverBD.BMS.repository.OrganizationMemberRepository;
import com.LifeSaverBD.BMS.repository.OrganizationRepository;

@Service
public class OrganizationService {
    
    @Autowired
    private OrganizationRepository organizationRepository;
    
    @Autowired
    private OrganizationMemberRepository memberRepository;
    
    // Organization Type Constants
    public static final String TYPE_VOLUNTARY = "VOLUNTARY";
    public static final String TYPE_CLUB = "CLUB";
    public static final String TYPE_NGO = "NGO";
    public static final String TYPE_COLLEGE_CLUB = "COLLEGE_CLUB";
    public static final String TYPE_HOSPITAL = "HOSPITAL";
    
    // Membership Status Constants
    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_ACTIVE = "ACTIVE";
    public static final String STATUS_REJECTED = "REJECTED";
    public static final String STATUS_LEFT = "LEFT";
    
    // Get all active organizations
    public Map<String, Object> getAllOrganizations() {
        List<Organization> organizations = organizationRepository.findAllActiveOrganizations();
        return formatOrganizationsResponse(organizations);
    }
    
    // Get featured organizations
    public Map<String, Object> getFeaturedOrganizations() {
        List<Organization> organizations = organizationRepository.findFeaturedOrganizations();
        return formatOrganizationsResponse(organizations);
    }
    
    // Search organizations
    public Map<String, Object> searchOrganizations(String keyword) {
        List<Organization> organizations = organizationRepository.searchOrganizations(keyword);
        return formatOrganizationsResponse(organizations);
    }
    
    // Filter organizations
    public Map<String, Object> filterOrganizations(String type, String district, Boolean hasActiveCampaigns) {
        List<Organization> organizations = organizationRepository.findByFilters(type, district, hasActiveCampaigns);
        return formatOrganizationsResponse(organizations);
    }
    
    // Get organization by ID
    @Transactional
    public Map<String, Object> getOrganizationById(Long id) {
        Optional<Organization> orgOpt = organizationRepository.findById(id);
        if (orgOpt.isPresent()) {
            Organization org = orgOpt.get();
            org.incrementViews();
            organizationRepository.save(org);
            return formatOrganizationDetail(org);
        }
        return Map.of("success", false, "message", "Organization not found");
    }
    
    // Get organization statistics
    public Map<String, Object> getOrganizationStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalOrganizations", organizationRepository.countActiveOrganizations());
        stats.put("totalMembers", organizationRepository.countTotalMembers());
        stats.put("voluntaryGroups", organizationRepository.countByOrganizationType(TYPE_VOLUNTARY));
        stats.put("clubs", organizationRepository.countByOrganizationType(TYPE_CLUB));
        stats.put("ngos", organizationRepository.countByOrganizationType(TYPE_NGO));
        return stats;
    }
    
    // Join organization (request to join)
    @Transactional
    public Map<String, Object> joinOrganization(Long organizationId, Long userId) {
        try {
            Optional<Organization> orgOpt = organizationRepository.findById(organizationId);
            if (!orgOpt.isPresent()) {
                return Map.of("success", false, "message", "Organization not found");
            }
            
            Organization org = orgOpt.get();
            User user = new User();
            user.setId(userId);
            
            // Check if already a member
            Optional<OrganizationMember> existingMember = memberRepository.findByUserIdAndOrganizationId(userId, organizationId);
            if (existingMember.isPresent()) {
                OrganizationMember member = existingMember.get();
                if (member.getMembershipStatus().equals(STATUS_ACTIVE)) {
                    return Map.of("success", false, "message", "You are already a member of this organization");
                } else if (member.getMembershipStatus().equals(STATUS_PENDING)) {
                    return Map.of("success", false, "message", "Your request is pending approval");
                }
            }
            
            // Create new membership
            OrganizationMember newMember = new OrganizationMember(org, user);
            
            // Auto-approve if approval not required
            if (!org.getApprovalRequired()) {
                newMember.approve();
                org.incrementMembers();
                organizationRepository.save(org);
            }
            
            memberRepository.save(newMember);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("status", newMember.getMembershipStatus());
            response.put("message", org.getApprovalRequired() ? 
                "Your request has been submitted and is pending approval" : 
                "You have successfully joined the organization");
            
            return response;
            
        } catch (Exception e) {
            return Map.of("success", false, "message", "Error joining organization: " + e.getMessage());
        }
    }
    
    // Get user's memberships
    public Map<String, Object> getUserMemberships(Long userId) {
        User user = new User();
        user.setId(userId);
        List<OrganizationMember> memberships = memberRepository.findByUser(user);
        
        List<Map<String, Object>> formatted = memberships.stream()
            .map(this::formatMembership)
            .collect(Collectors.toList());
        
        return Map.of(
            "success", true,
            "memberships", formatted
        );
    }
    
    // Get member dashboard data
    public Map<String, Object> getMemberDashboard(Long userId, Long organizationId) {
        Optional<OrganizationMember> memberOpt = memberRepository.findByUserIdAndOrganizationId(userId, organizationId);
        
        if (!memberOpt.isPresent()) {
            return Map.of("success", false, "message", "Membership not found");
        }
        
        OrganizationMember member = memberOpt.get();
        Organization org = member.getOrganization();
        
        Map<String, Object> dashboard = new HashMap<>();
        dashboard.put("success", true);
        dashboard.put("organization", formatOrganizationBasic(org));
        dashboard.put("membershipStatus", member.getMembershipStatus());
        dashboard.put("role", member.getRole());
        dashboard.put("joinedDate", formatDate(member.getJoinedAt()));
        dashboard.put("memberSince", getMemberSince(member.getJoinedAt()));
        
        // Contribution metrics
        Map<String, Object> contributions = new HashMap<>();
        contributions.put("donations", member.getDonationsViaMember());
        contributions.put("volunteerHours", member.getVolunteerHours());
        contributions.put("eventsAttended", member.getEventsAttended());
        contributions.put("tasksCompleted", member.getTasksCompleted());
        contributions.put("campaignsParticipated", member.getCampaignsParticipated());
        contributions.put("recognitionPoints", member.getRecognitionPoints());
        dashboard.put("contributions", contributions);
        
        // Badges and achievements
        dashboard.put("badges", parseBadges(member.getBadges()));
        dashboard.put("isTopContributor", member.getIsTopContributor());
        dashboard.put("isVolunteerLeader", member.getIsVolunteerLeader());
        
        return dashboard;
    }
    
    // Leave organization
    @Transactional
    public Map<String, Object> leaveOrganization(Long userId, Long organizationId) {
        try {
            Optional<OrganizationMember> memberOpt = memberRepository.findByUserIdAndOrganizationId(userId, organizationId);
            
            if (!memberOpt.isPresent()) {
                return Map.of("success", false, "message", "Membership not found");
            }
            
            OrganizationMember member = memberOpt.get();
            
            if (!member.getMembershipStatus().equals(STATUS_ACTIVE)) {
                return Map.of("success", false, "message", "You are not an active member");
            }
            
            member.leave();
            memberRepository.save(member);
            
            // Decrement organization member count
            Organization org = member.getOrganization();
            org.decrementMembers();
            organizationRepository.save(org);
            
            return Map.of("success", true, "message", "You have successfully left the organization");
            
        } catch (Exception e) {
            return Map.of("success", false, "message", "Error leaving organization: " + e.getMessage());
        }
    }
    
    // Get organization members
    public Map<String, Object> getOrganizationMembers(Long organizationId) {
        Organization org = new Organization();
        org.setId(organizationId);
        
        List<OrganizationMember> members = memberRepository.findActiveByOrganization(org);
        
        List<Map<String, Object>> formatted = members.stream()
            .limit(50) // Limit for performance
            .map(this::formatMemberBasic)
            .collect(Collectors.toList());
        
        return Map.of(
            "success", true,
            "members", formatted,
            "totalCount", members.size()
        );
    }
    
    // Check membership status
    public Map<String, Object> checkMembershipStatus(Long userId, Long organizationId) {
        Optional<OrganizationMember> memberOpt = memberRepository.findByUserIdAndOrganizationId(userId, organizationId);
        
        if (!memberOpt.isPresent()) {
            return Map.of("success", true, "isMember", false, "status", "NONE");
        }
        
        OrganizationMember member = memberOpt.get();
        return Map.of(
            "success", true,
            "isMember", true,
            "status", member.getMembershipStatus(),
            "role", member.getRole()
        );
    }
    
    // Format organizations response
    private Map<String, Object> formatOrganizationsResponse(List<Organization> organizations) {
        List<Map<String, Object>> formatted = organizations.stream()
            .map(this::formatOrganizationCard)
            .collect(Collectors.toList());
        
        return Map.of(
            "success", true,
            "organizations", formatted,
            "count", formatted.size()
        );
    }
    
    // Format organization card (for list view)
    private Map<String, Object> formatOrganizationCard(Organization org) {
        Map<String, Object> card = new HashMap<>();
        card.put("id", org.getId());
        card.put("name", org.getOrganizationName());
        card.put("description", truncate(org.getDescription(), 150));
        card.put("organizationType", org.getOrganizationType());
        card.put("organizationTypeName", getOrganizationTypeName(org.getOrganizationType()));
        card.put("location", org.getFullAddress());
        card.put("district", org.getDistrict());
        card.put("city", org.getCity());
        card.put("logoUrl", org.getOrganizationLogoPath() != null ? org.getOrganizationLogoPath() : "/images/default-org-logo.png");
        card.put("membersCount", org.getMembersCount());
        card.put("activeCampaignsCount", org.getActiveCampaignsCount());
        card.put("totalDonations", org.getTotalDonations());
        card.put("isVerified", org.getIsVerified());
        card.put("isFeatured", org.getIsFeatured());
        card.put("approvalRequired", org.getApprovalRequired());
        return card;
    }
    
    // Format organization detail (for detail page)
    private Map<String, Object> formatOrganizationDetail(Organization org) {
        Map<String, Object> detail = formatOrganizationCard(org);
        detail.put("mission", org.getMission());
        detail.put("history", org.getHistory());
        detail.put("activities", org.getActivities());
        detail.put("address", org.getFullAddress());
        detail.put("bannerUrl", org.getBannerUrl());
        detail.put("contactPerson", org.getContactPersonName());
        detail.put("contactPhone", org.getContactPhone());
        detail.put("contactEmail", org.getContactEmail());
        detail.put("website", org.getWebsite());
        detail.put("activeDonorsCount", org.getActiveDonorsCount());
        detail.put("livesSaved", org.getLivesSaved());
        detail.put("viewsCount", org.getViewsCount());
        detail.put("foundedYear", org.getFoundedYear());
        detail.put("createdDate", formatDate(org.getCreatedAt()));
        detail.put("success", true);
        return detail;
    }
    
    // Format organization basic info
    private Map<String, Object> formatOrganizationBasic(Organization org) {
        Map<String, Object> basic = new HashMap<>();
        basic.put("id", org.getId());
        basic.put("name", org.getOrganizationName());
        basic.put("logoUrl", org.getOrganizationLogoPath());
        basic.put("organizationType", getOrganizationTypeName(org.getOrganizationType()));
        return basic;
    }
    
    // Format membership
    private Map<String, Object> formatMembership(OrganizationMember member) {
        Map<String, Object> membership = new HashMap<>();
        membership.put("id", member.getId());
        membership.put("organization", formatOrganizationBasic(member.getOrganization()));
        membership.put("status", member.getMembershipStatus());
        membership.put("role", member.getRole());
        membership.put("joinedDate", formatDate(member.getJoinedAt()));
        membership.put("donations", member.getDonationsViaMember());
        membership.put("volunteerHours", member.getVolunteerHours());
        membership.put("recognitionPoints", member.getRecognitionPoints());
        return membership;
    }
    
    // Format member basic info
    private Map<String, Object> formatMemberBasic(OrganizationMember member) {
        Map<String, Object> memberInfo = new HashMap<>();
        memberInfo.put("userId", member.getUser().getId());
        memberInfo.put("userName", member.getUser().getName());
        memberInfo.put("role", member.getRole());
        memberInfo.put("joinedDate", formatDate(member.getJoinedAt()));
        memberInfo.put("donations", member.getDonationsViaMember());
        memberInfo.put("isTopContributor", member.getIsTopContributor());
        return memberInfo;
    }
    
    // Get organization type display name
    private String getOrganizationTypeName(String type) {
        if (type == null) return "Organization";
        switch (type) {
            case TYPE_VOLUNTARY: return "Voluntary Blood Donor Group";
            case TYPE_CLUB: return "Blood Donor Club";
            case TYPE_NGO: return "NGO";
            case TYPE_COLLEGE_CLUB: return "College Club";
            case TYPE_HOSPITAL: return "Hospital";
            default: return "Organization";
        }
    }
    
    // Parse badges from string
    private List<String> parseBadges(String badgesString) {
        if (badgesString == null || badgesString.isEmpty()) {
            return new ArrayList<>();
        }
        return Arrays.asList(badgesString.split(","));
    }
    
    // Format date
    private String formatDate(LocalDateTime dateTime) {
        if (dateTime == null) return "";
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM dd, yyyy");
        return dateTime.format(formatter);
    }
    
    // Get member since duration
    private String getMemberSince(LocalDateTime joinedAt) {
        if (joinedAt == null) return "";
        
        long days = ChronoUnit.DAYS.between(joinedAt, LocalDateTime.now());
        long months = ChronoUnit.MONTHS.between(joinedAt, LocalDateTime.now());
        long years = ChronoUnit.YEARS.between(joinedAt, LocalDateTime.now());
        
        if (years > 0) {
            return years + " year" + (years > 1 ? "s" : "");
        } else if (months > 0) {
            return months + " month" + (months > 1 ? "s" : "");
        } else if (days > 0) {
            return days + " day" + (days > 1 ? "s" : "");
        } else {
            return "Today";
        }
    }
    
    // Truncate text
    private String truncate(String text, int maxLength) {
        if (text == null) return "";
        if (text.length() <= maxLength) return text;
        return text.substring(0, maxLength) + "...";
    }
}

package com.LifeSaverBD.BMS.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "organization_members")
public class OrganizationMember {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;
    
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @Column(nullable = false, length = 20)
    private String membershipStatus = "PENDING"; // PENDING, ACTIVE, REJECTED, LEFT, SUSPENDED
    
    @Column(length = 50)
    private String role = "MEMBER"; // MEMBER, VOLUNTEER, COORDINATOR, ADMIN
    
    private LocalDateTime joinedAt;
    
    private LocalDateTime approvedAt;
    
    private LocalDateTime leftAt;
    
    @Column(columnDefinition = "TEXT")
    private String rejectionReason;
    
    // Contribution Metrics
    private Integer donationsViaMember = 0;
    
    private Integer volunteerHours = 0;
    
    private Integer eventsAttended = 0;
    
    private Integer tasksCompleted = 0;
    
    private Integer campaignsParticipated = 0;
    
    @Column(columnDefinition = "TEXT")
    private String badges; // Comma-separated badge IDs or JSON
    
    @Column(columnDefinition = "TEXT")
    private String achievements; // JSON array of achievements
    
    // Recognition
    private Boolean isTopContributor = false;
    
    private Boolean isVolunteerLeader = false;
    
    private Integer recognitionPoints = 0;
    
    @Column(updatable = false)
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
    
    // Constructors
    public OrganizationMember() {
    }
    
    public OrganizationMember(Organization organization, User user) {
        this.organization = organization;
        this.user = user;
        this.membershipStatus = "PENDING";
    }
    
    // Lifecycle callbacks
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    // Helper methods
    public void approve() {
        this.membershipStatus = "ACTIVE";
        this.approvedAt = LocalDateTime.now();
        if (this.joinedAt == null) {
            this.joinedAt = LocalDateTime.now();
        }
    }
    
    public void reject(String reason) {
        this.membershipStatus = "REJECTED";
        this.rejectionReason = reason;
    }
    
    public void leave() {
        this.membershipStatus = "LEFT";
        this.leftAt = LocalDateTime.now();
    }
    
    public void incrementDonations() {
        this.donationsViaMember = (this.donationsViaMember == null ? 0 : this.donationsViaMember) + 1;
    }
    
    public void addVolunteerHours(int hours) {
        this.volunteerHours = (this.volunteerHours == null ? 0 : this.volunteerHours) + hours;
    }
    
    public void incrementEventsAttended() {
        this.eventsAttended = (this.eventsAttended == null ? 0 : this.eventsAttended) + 1;
    }
    
    public void incrementTasksCompleted() {
        this.tasksCompleted = (this.tasksCompleted == null ? 0 : this.tasksCompleted) + 1;
    }
    
    public void addRecognitionPoints(int points) {
        this.recognitionPoints = (this.recognitionPoints == null ? 0 : this.recognitionPoints) + points;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Organization getOrganization() {
        return organization;
    }
    
    public void setOrganization(Organization organization) {
        this.organization = organization;
    }
    
    public User getUser() {
        return user;
    }
    
    public void setUser(User user) {
        this.user = user;
    }
    
    public String getMembershipStatus() {
        return membershipStatus;
    }
    
    public void setMembershipStatus(String membershipStatus) {
        this.membershipStatus = membershipStatus;
    }
    
    public String getRole() {
        return role;
    }
    
    public void setRole(String role) {
        this.role = role;
    }
    
    public LocalDateTime getJoinedAt() {
        return joinedAt;
    }
    
    public void setJoinedAt(LocalDateTime joinedAt) {
        this.joinedAt = joinedAt;
    }
    
    public LocalDateTime getApprovedAt() {
        return approvedAt;
    }
    
    public void setApprovedAt(LocalDateTime approvedAt) {
        this.approvedAt = approvedAt;
    }
    
    public LocalDateTime getLeftAt() {
        return leftAt;
    }
    
    public void setLeftAt(LocalDateTime leftAt) {
        this.leftAt = leftAt;
    }
    
    public String getRejectionReason() {
        return rejectionReason;
    }
    
    public void setRejectionReason(String rejectionReason) {
        this.rejectionReason = rejectionReason;
    }
    
    public Integer getDonationsViaMember() {
        return donationsViaMember;
    }
    
    public void setDonationsViaMember(Integer donationsViaMember) {
        this.donationsViaMember = donationsViaMember;
    }
    
    public Integer getVolunteerHours() {
        return volunteerHours;
    }
    
    public void setVolunteerHours(Integer volunteerHours) {
        this.volunteerHours = volunteerHours;
    }
    
    public Integer getEventsAttended() {
        return eventsAttended;
    }
    
    public void setEventsAttended(Integer eventsAttended) {
        this.eventsAttended = eventsAttended;
    }
    
    public Integer getTasksCompleted() {
        return tasksCompleted;
    }
    
    public void setTasksCompleted(Integer tasksCompleted) {
        this.tasksCompleted = tasksCompleted;
    }
    
    public Integer getCampaignsParticipated() {
        return campaignsParticipated;
    }
    
    public void setCampaignsParticipated(Integer campaignsParticipated) {
        this.campaignsParticipated = campaignsParticipated;
    }
    
    public String getBadges() {
        return badges;
    }
    
    public void setBadges(String badges) {
        this.badges = badges;
    }
    
    public String getAchievements() {
        return achievements;
    }
    
    public void setAchievements(String achievements) {
        this.achievements = achievements;
    }
    
    public Boolean getIsTopContributor() {
        return isTopContributor;
    }
    
    public void setIsTopContributor(Boolean isTopContributor) {
        this.isTopContributor = isTopContributor;
    }
    
    public Boolean getIsVolunteerLeader() {
        return isVolunteerLeader;
    }
    
    public void setIsVolunteerLeader(Boolean isVolunteerLeader) {
        this.isVolunteerLeader = isVolunteerLeader;
    }
    
    public Integer getRecognitionPoints() {
        return recognitionPoints;
    }
    
    public void setRecognitionPoints(Integer recognitionPoints) {
        this.recognitionPoints = recognitionPoints;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}

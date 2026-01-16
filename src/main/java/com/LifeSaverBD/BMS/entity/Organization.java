package com.LifeSaverBD.BMS.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

@Entity
@Table(name = "organizations")
public class Organization {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // User relationship
    @OneToOne
    @JoinColumn(name = "user_id")
    private User user;

    // Organization Information
    @Column(nullable = false)
    private String organizationName;
    @Column(nullable = false)
    private String organizationType; // Voluntary, College, NGO, Other

    private String registrationNumber;

    @Column(nullable = false, unique = true)
    private String organizationEmail;

    @Column(nullable = false)
    private String organizationPhone;

    // Contact Person Details
    private String contactPersonName;
    private String designation;
    private String contactPhone;
    private String contactEmail;

    // Address & Location
    private String division;
    private String district;
    private String upazila;

    @Column(columnDefinition = "TEXT")
    private String fullAddress;

    // Security
    @Column(nullable = false)
    private String password;

    // Document Paths
    private String registrationCertificatePath;
    private String contactPersonIdPath;
    private String organizationLogoPath;

    // Additional Information for Join Organization Feature
    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(length = 500)
    private String mission;

    @Column(length = 1000)
    private String history;

    @Column(length = 500)
    private String activities;

    @Column(length = 100)
    private String city;

    @Column(length = 255)
    private String bannerUrl;

    @Column(length = 200)
    private String website;

    private Integer membersCount = 0;

    private Integer activeDonorsCount = 0;

    private Integer activeCampaignsCount = 0;

    private Integer totalDonations = 0;

    private Integer livesSaved = 0;

    @Column(nullable = false)
    private Boolean approvalRequired = false;

    @Column(nullable = false, length = 20)
    private String status = "ACTIVE"; // ACTIVE, INACTIVE, SUSPENDED

    private Boolean isFeatured = false;

    private Boolean isVerified = false;

    private Integer viewsCount = 0;

    private LocalDateTime updatedAt;

    @Column(length = 100)
    private String foundedYear;

    // Metadata
    private boolean enabled = true;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    // Constructors
    public Organization() {
    }

    // Lifecycle callbacks
    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Helper methods
    public void incrementViews() {
        this.viewsCount = (this.viewsCount == null ? 0 : this.viewsCount) + 1;
    }

    public void incrementMembers() {
        this.membersCount = (this.membersCount == null ? 0 : this.membersCount) + 1;
    }

    public void decrementMembers() {
        this.membersCount = Math.max(0, (this.membersCount == null ? 0 : this.membersCount) - 1);
    }

    public void incrementActiveDonors() {
        this.activeDonorsCount = (this.activeDonorsCount == null ? 0 : this.activeDonorsCount) + 1;
    }

    public void incrementDonations() {
        this.totalDonations = (this.totalDonations == null ? 0 : this.totalDonations) + 1;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getOrganizationName() {
        return organizationName;
    }

    public void setOrganizationName(String organizationName) {
        this.organizationName = organizationName;
    }

    public String getOrganizationType() {
        return organizationType;
    }

    public void setOrganizationType(String organizationType) {
        this.organizationType = organizationType;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public void setRegistrationNumber(String registrationNumber) {
        this.registrationNumber = registrationNumber;
    }

    public String getOrganizationEmail() {
        return organizationEmail;
    }

    public void setOrganizationEmail(String organizationEmail) {
        this.organizationEmail = organizationEmail;
    }

    public String getOrganizationPhone() {
        return organizationPhone;
    }

    public void setOrganizationPhone(String organizationPhone) {
        this.organizationPhone = organizationPhone;
    }

    public String getContactPersonName() {
        return contactPersonName;
    }

    public void setContactPersonName(String contactPersonName) {
        this.contactPersonName = contactPersonName;
    }

    public String getDesignation() {
        return designation;
    }

    public void setDesignation(String designation) {
        this.designation = designation;
    }

    public String getContactPhone() {
        return contactPhone;
    }

    public void setContactPhone(String contactPhone) {
        this.contactPhone = contactPhone;
    }

    public String getContactEmail() {
        return contactEmail;
    }

    public void setContactEmail(String contactEmail) {
        this.contactEmail = contactEmail;
    }

    public String getDivision() {
        return division;
    }

    public void setDivision(String division) {
        this.division = division;
    }

    public String getDistrict() {
        return district;
    }

    public void setDistrict(String district) {
        this.district = district;
    }

    public String getUpazila() {
        return upazila;
    }

    public void setUpazila(String upazila) {
        this.upazila = upazila;
    }

    public String getFullAddress() {
        return fullAddress;
    }

    public void setFullAddress(String fullAddress) {
        this.fullAddress = fullAddress;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRegistrationCertificatePath() {
        return registrationCertificatePath;
    }

    public void setRegistrationCertificatePath(String registrationCertificatePath) {
        this.registrationCertificatePath = registrationCertificatePath;
    }

    public String getContactPersonIdPath() {
        return contactPersonIdPath;
    }

    public void setContactPersonIdPath(String contactPersonIdPath) {
        this.contactPersonIdPath = contactPersonIdPath;
    }

    public String getOrganizationLogoPath() {
        return organizationLogoPath;
    }

    public void setOrganizationLogoPath(String organizationLogoPath) {
        this.organizationLogoPath = organizationLogoPath;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getMission() {
        return mission;
    }

    public void setMission(String mission) {
        this.mission = mission;
    }

    public String getHistory() {
        return history;
    }

    public void setHistory(String history) {
        this.history = history;
    }

    public String getActivities() {
        return activities;
    }

    public void setActivities(String activities) {
        this.activities = activities;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getBannerUrl() {
        return bannerUrl;
    }

    public void setBannerUrl(String bannerUrl) {
        this.bannerUrl = bannerUrl;
    }

    public String getWebsite() {
        return website;
    }

    public void setWebsite(String website) {
        this.website = website;
    }

    public Integer getMembersCount() {
        return membersCount;
    }

    public void setMembersCount(Integer membersCount) {
        this.membersCount = membersCount;
    }

    public Integer getActiveDonorsCount() {
        return activeDonorsCount;
    }

    public void setActiveDonorsCount(Integer activeDonorsCount) {
        this.activeDonorsCount = activeDonorsCount;
    }

    public Integer getActiveCampaignsCount() {
        return activeCampaignsCount;
    }

    public void setActiveCampaignsCount(Integer activeCampaignsCount) {
        this.activeCampaignsCount = activeCampaignsCount;
    }

    public Integer getTotalDonations() {
        return totalDonations;
    }

    public void setTotalDonations(Integer totalDonations) {
        this.totalDonations = totalDonations;
    }

    public Integer getLivesSaved() {
        return livesSaved;
    }

    public void setLivesSaved(Integer livesSaved) {
        this.livesSaved = livesSaved;
    }

    public Boolean getApprovalRequired() {
        return approvalRequired;
    }

    public void setApprovalRequired(Boolean approvalRequired) {
        this.approvalRequired = approvalRequired;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Boolean getIsFeatured() {
        return isFeatured;
    }

    public void setIsFeatured(Boolean isFeatured) {
        this.isFeatured = isFeatured;
    }

    public Boolean getIsVerified() {
        return isVerified;
    }

    public void setIsVerified(Boolean isVerified) {
        this.isVerified = isVerified;
    }

    public Integer getViewsCount() {
        return viewsCount;
    }

    public void setViewsCount(Integer viewsCount) {
        this.viewsCount = viewsCount;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getFoundedYear() {
        return foundedYear;
    }

    public void setFoundedYear(String foundedYear) {
        this.foundedYear = foundedYear;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }
}

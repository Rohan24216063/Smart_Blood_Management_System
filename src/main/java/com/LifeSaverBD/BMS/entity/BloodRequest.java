package com.LifeSaverBD.BMS.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

@Entity
@Table(name = "blood_requests")
@JsonIgnoreProperties({"user", "hospital", "organization", "hibernateLazyInitializer", "handler"})
public class BloodRequest {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String patientName;
    
    private Integer patientAge;
    
    private String patientGender;
    
    @Column(nullable = false)
    private String contactNumber;
    
    private String email;
    
    @Column(nullable = false)
    private String bloodGroup;
    
    private Integer unitsRequired;
    
    @Column(name = "required_date", nullable = false)
    private LocalDate requiredDate;
    
    @Column(name = "needed_date", nullable = false)
    private LocalDate neededDate;
    
    private LocalTime requiredTime;
    
    @Column(nullable = false, columnDefinition = "TEXT")
    private String reason;
    
    @Column(nullable = false)
    private Boolean isUrgent = false;
    
    @Column(nullable = false)
    private String hospitalName;
    
    @Column(nullable = false, columnDefinition = "TEXT")
    private String hospitalAddress;
    
    @Column(nullable = false)
    private String location;
    
    private String city;
    
    private String area;
    
    @Column(nullable = false)
    private String privacy = "PUBLIC";
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RequestStatus status = RequestStatus.PENDING;
    
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(nullable = false)
    private LocalDateTime updatedAt;
    
    // Relationships
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hospital_id")
    private Hospital hospital;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id")
    private Organization organization;
    
    private String urgencyLevel = "NORMAL"; // NORMAL, URGENT, EMERGENCY
    
    private String attachmentPath; // For medical documents
    
    private String alternativeContact; // Email or phone
    
    private Integer viewCount = 0; // How many people viewed
    
    private Integer interestedCount = 0; // How many donors interested
    
    @Column(nullable = false)
    private Boolean isFulfilled = false; // Is the request fulfilled
    
    public enum RequestStatus {
        PENDING, IN_PROGRESS, FULFILLED, CANCELLED
    }
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        // Set neededDate same as requiredDate if not already set
        if (neededDate == null && requiredDate != null) {
            neededDate = requiredDate;
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getPatientName() {
        return patientName;
    }
    
    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }
    
    public Integer getPatientAge() {
        return patientAge;
    }
    
    public void setPatientAge(Integer patientAge) {
        this.patientAge = patientAge;
    }
    
    public String getPatientGender() {
        return patientGender;
    }
    
    public void setPatientGender(String patientGender) {
        this.patientGender = patientGender;
    }
    
    public String getContactNumber() {
        return contactNumber;
    }
    
    public void setContactNumber(String contactNumber) {
        this.contactNumber = contactNumber;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getBloodGroup() {
        return bloodGroup;
    }
    
    public void setBloodGroup(String bloodGroup) {
        this.bloodGroup = bloodGroup;
    }
    
    public Integer getUnitsRequired() {
        return unitsRequired;
    }
    
    public void setUnitsRequired(Integer unitsRequired) {
        this.unitsRequired = unitsRequired;
    }
    
    public LocalDate getRequiredDate() {
        return requiredDate;
    }
    
    public void setRequiredDate(LocalDate requiredDate) {
        this.requiredDate = requiredDate;
    }
    
    public LocalDate getNeededDate() {
        return neededDate;
    }
    
    public void setNeededDate(LocalDate neededDate) {
        this.neededDate = neededDate;
    }
    
    public LocalTime getRequiredTime() {
        return requiredTime;
    }
    
    public void setRequiredTime(String requiredTime) {
        if (requiredTime != null && !requiredTime.isEmpty()) {
            this.requiredTime = LocalTime.parse(requiredTime);
        }
    }
    
    public String getReason() {
        return reason;
    }
    
    public void setReason(String reason) {
        this.reason = reason;
    }
    
    public Boolean getIsUrgent() {
        return isUrgent;
    }
    
    public void setIsUrgent(Boolean isUrgent) {
        this.isUrgent = isUrgent;
    }
    
    public String getHospitalName() {
        return hospitalName;
    }
    
    public void setHospitalName(String hospitalName) {
        this.hospitalName = hospitalName;
    }
    
    public String getHospitalAddress() {
        return hospitalAddress;
    }
    
    public void setHospitalAddress(String hospitalAddress) {
        this.hospitalAddress = hospitalAddress;
    }
    
    public String getLocation() {
        return location;
    }
    
    public void setLocation(String location) {
        this.location = location;
    }
    
    public String getCity() {
        return city;
    }
    
    public void setCity(String city) {
        this.city = city;
    }
    
    public String getArea() {
        return area;
    }
    
    public void setArea(String area) {
        this.area = area;
    }
    
    public String getPrivacy() {
        return privacy;
    }
    
    public void setPrivacy(String privacy) {
        this.privacy = privacy;
    }
    
    public RequestStatus getStatus() {
        return status;
    }
    
    public void setStatus(RequestStatus status) {
        this.status = status;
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
    
    public User getUser() {
        return user;
    }
    
    public void setUser(User user) {
        this.user = user;
    }
    
    public Hospital getHospital() {
        return hospital;
    }
    
    public void setHospital(Hospital hospital) {
        this.hospital = hospital;
    }
    
    public Organization getOrganization() {
        return organization;
    }
    
    public void setOrganization(Organization organization) {
        this.organization = organization;
    }
    
    public String getUrgencyLevel() {
        return urgencyLevel;
    }
    
    public void setUrgencyLevel(String urgencyLevel) {
        this.urgencyLevel = urgencyLevel;
    }
    
    public String getAttachmentPath() {
        return attachmentPath;
    }
    
    public void setAttachmentPath(String attachmentPath) {
        this.attachmentPath = attachmentPath;
    }
    
    public String getAlternativeContact() {
        return alternativeContact;
    }
    
    public void setAlternativeContact(String alternativeContact) {
        this.alternativeContact = alternativeContact;
    }
    
    public Integer getViewCount() {
        return viewCount;
    }
    
    public void setViewCount(Integer viewCount) {
        this.viewCount = viewCount;
    }
    
    public Integer getInterestedCount() {
        return interestedCount;
    }
    
    public void setInterestedCount(Integer interestedCount) {
        this.interestedCount = interestedCount;
    }
    
    public Boolean getIsFulfilled() {
        return isFulfilled;
    }
    
    public void setIsFulfilled(Boolean isFulfilled) {
        this.isFulfilled = isFulfilled;
    }
}

package com.LifeSaverBD.BMS.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

@Entity
@Table(name = "donors")
public class Donor {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private Long userId;

    @Column(unique = true)
    private String donorId;
    
    @Column(nullable = false)
    private String name;

    private String fullName;
    
    @Column(nullable = false)
    private String bloodGroup;
    
    @Column(nullable = false)
    private String location;

    private String district;
    private String thana;
    
    @Column(columnDefinition = "TEXT")
    private String address;
    
    @Column(nullable = false)
    private String phoneNumber;

    private String phone;
    
    @Column(nullable = false)
    private String email;

    private LocalDate dateOfBirth;
    
    @Column(columnDefinition = "TEXT")
    private String preferredDonationArea;

    private LocalDate lastDonationDate;

    private Integer weight;

    private String availabilityStatus; // available, unavailable, after_date

    private LocalDate availableFromDate;

    @Column(columnDefinition = "TEXT")
    private String healthConditions;

    @Column(columnDefinition = "TEXT")
    private String endorsement;

    private String nidFilePath;
    private String healthCertificatePath;
    private String donationCertificatePath;

    private boolean verified = false;
    
    @Column(nullable = false)
    private Integer donationCount = 0;
    
    @Column(nullable = false)
    private Boolean isActive = true;
    
    @Column(nullable = false)
    private LocalDateTime registeredAt = LocalDateTime.now();

    private LocalDateTime registrationDate;

    private LocalDateTime updatedDate;
    
    private String photoUrl;
    
    // Location tracking for map integration
    private Double latitude;
    private Double longitude;
    
    // Response rate for AI matching
    private Integer responseRate = 100; // Percentage (0-100)
    
    // Reliability score for AI ranking
    private Integer reliabilityScore = 100; // 0-100
    
    // Last active timestamp
    private LocalDateTime lastActiveAt;
    
    // Total requests received
    private Integer totalRequests = 0;
    
    // Total requests responded
    private Integer totalResponses = 0;
    
    // Constructors
    public Donor() {
        this.registrationDate = LocalDateTime.now();
    }
    
    public Donor(String name, String bloodGroup, String location, 
                String phoneNumber, String email) {
        this.name = name;
        this.bloodGroup = bloodGroup;
        this.location = location;
        this.phoneNumber = phoneNumber;
        this.email = email;
        this.registrationDate = LocalDateTime.now();
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getDonorId() {
        return donorId;
    }

    public void setDonorId(String donorId) {
        this.donorId = donorId;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }

    public String getFullName() {
        return fullName != null ? fullName : name;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
        if (this.name == null) {
            this.name = fullName;
        }
    }
    
    public String getBloodGroup() {
        return bloodGroup;
    }
    
    public void setBloodGroup(String bloodGroup) {
        this.bloodGroup = bloodGroup;
    }
    
    public String getLocation() {
        return location;
    }
    
    public void setLocation(String location) {
        this.location = location;
    }

    public String getDistrict() {
        return district;
    }

    public void setDistrict(String district) {
        this.district = district;
        if (this.location == null) {
            this.location = district;
        }
    }

    public String getThana() {
        return thana;
    }

    public void setThana(String thana) {
        this.thana = thana;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }
    
    public String getPhoneNumber() {
        return phoneNumber;
    }
    
    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
        if (this.phone == null) {
            this.phone = phoneNumber;
        }
    }

    public String getPhone() {
        return phone != null ? phone : phoneNumber;
    }

    public void setPhone(String phone) {
        this.phone = phone;
        if (this.phoneNumber == null) {
            this.phoneNumber = phone;
        }
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getPreferredDonationArea() {
        return preferredDonationArea;
    }

    public void setPreferredDonationArea(String preferredDonationArea) {
        this.preferredDonationArea = preferredDonationArea;
    }

    public LocalDate getLastDonationDate() {
        return lastDonationDate;
    }

    public void setLastDonationDate(LocalDate lastDonationDate) {
        this.lastDonationDate = lastDonationDate;
    }

    public Integer getWeight() {
        return weight;
    }

    public void setWeight(Integer weight) {
        this.weight = weight;
    }

    public String getAvailabilityStatus() {
        return availabilityStatus;
    }

    public void setAvailabilityStatus(String availabilityStatus) {
        this.availabilityStatus = availabilityStatus;
    }

    public LocalDate getAvailableFromDate() {
        return availableFromDate;
    }

    public void setAvailableFromDate(LocalDate availableFromDate) {
        this.availableFromDate = availableFromDate;
    }

    public String getHealthConditions() {
        return healthConditions;
    }

    public void setHealthConditions(String healthConditions) {
        this.healthConditions = healthConditions;
    }

    public String getEndorsement() {
        return endorsement;
    }

    public void setEndorsement(String endorsement) {
        this.endorsement = endorsement;
    }

    public String getNidFilePath() {
        return nidFilePath;
    }

    public void setNidFilePath(String nidFilePath) {
        this.nidFilePath = nidFilePath;
    }

    public String getHealthCertificatePath() {
        return healthCertificatePath;
    }

    public void setHealthCertificatePath(String healthCertificatePath) {
        this.healthCertificatePath = healthCertificatePath;
    }

    public String getDonationCertificatePath() {
        return donationCertificatePath;
    }

    public void setDonationCertificatePath(String donationCertificatePath) {
        this.donationCertificatePath = donationCertificatePath;
    }

    public boolean isVerified() {
        return verified;
    }

    public void setVerified(boolean verified) {
        this.verified = verified;
    }

    public LocalDateTime getRegistrationDate() {
        return registrationDate != null ? registrationDate : registeredAt;
    }

    public void setRegistrationDate(LocalDateTime registrationDate) {
        this.registrationDate = registrationDate;
    }

    public LocalDateTime getUpdatedDate() {
        return updatedDate;
    }

    public void setUpdatedDate(LocalDateTime updatedDate) {
        this.updatedDate = updatedDate;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public Integer getDonationCount() {
        return donationCount;
    }
    
    public void setDonationCount(Integer donationCount) {
        this.donationCount = donationCount;
    }
    
    public Boolean getIsActive() {
        return isActive;
    }
    
    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }
    
    public LocalDateTime getRegisteredAt() {
        return registeredAt;
    }
    
    public void setRegisteredAt(LocalDateTime registeredAt) {
        this.registeredAt = registeredAt;
    }
    
    public String getPhotoUrl() {
        return photoUrl;
    }
    
    public void setPhotoUrl(String photoUrl) {
        this.photoUrl = photoUrl;
    }
    
    public Double getLatitude() {
        return latitude;
    }
    
    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }
    
    public Double getLongitude() {
        return longitude;
    }
    
    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }
    
    public Integer getResponseRate() {
        return responseRate;
    }
    
    public void setResponseRate(Integer responseRate) {
        this.responseRate = responseRate;
    }
    
    public Integer getReliabilityScore() {
        return reliabilityScore;
    }
    
    public void setReliabilityScore(Integer reliabilityScore) {
        this.reliabilityScore = reliabilityScore;
    }
    
    public LocalDateTime getLastActiveAt() {
        return lastActiveAt;
    }
    
    public void setLastActiveAt(LocalDateTime lastActiveAt) {
        this.lastActiveAt = lastActiveAt;
    }
    
    public Integer getTotalRequests() {
        return totalRequests;
    }
    
    public void setTotalRequests(Integer totalRequests) {
        this.totalRequests = totalRequests;
    }
    
    public Integer getTotalResponses() {
        return totalResponses;
    }
    
    public void setTotalResponses(Integer totalResponses) {
        this.totalResponses = totalResponses;
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedDate = LocalDateTime.now();
    }
}

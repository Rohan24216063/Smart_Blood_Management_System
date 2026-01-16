package com.LifeSaverBD.BMS.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "hospitals")
public class Hospital {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // User relationship
    @OneToOne
    @JoinColumn(name = "user_id")
    private User user;

    // Hospital Information
    @Column(nullable = false)
    private String hospitalName;

    // Alias for hospitalName (for database compatibility)
    @Column(name = "name", nullable = true)
    private String name;

    @Column(nullable = false)
    private String hospitalType; // Government, Private, NGO

    private String licenseNumber;

    @Column(name = "hospital_email", nullable = false, unique = true)
    private String hospitalEmail;

    // Alias for hospitalEmail (for database compatibility)
    @Column(name = "email", nullable = true)
    private String email;

    @Column(name = "hospital_phone", nullable = false)
    private String hospitalPhone;

    // Alias for hospitalPhone (for database compatibility)
    @Column(name = "phone_number", nullable = true)
    private String phoneNumber;

    // Contact Person Details
    private String contactPersonName;
    private String designation;
    private String contactPhone;
    private String contactEmail;

    // Location
    @Column(columnDefinition = "TEXT")
    private String fullAddress;

    @Column(name = "location", nullable = true)
    private String location = ""; // Default empty string for database compatibility

    // Security
    @Column(nullable = false)
    private String password;

    // Document Paths
    private String hospitalLicensePath;
    private String contactPersonIdPath;

    // Metadata
    @Column(name = "is_active", nullable = false)
    private boolean isActive = true;

    @Column(name = "enabled", nullable = false)
    private boolean enabled = true;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "registered_at", nullable = false)
    private LocalDateTime registeredAt = LocalDateTime.now();

    // Constructors
    public Hospital() {
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getHospitalName() {
        return hospitalName;
    }

    public void setHospitalName(String hospitalName) {
        this.hospitalName = hospitalName;
        this.name = hospitalName; // Sync with name field
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
        this.hospitalName = name; // Sync with hospitalName field
    }

    public String getHospitalType() {
        return hospitalType;
    }

    public void setHospitalType(String hospitalType) {
        this.hospitalType = hospitalType;
    }

    public String getLicenseNumber() {
        return licenseNumber;
    }

    public void setLicenseNumber(String licenseNumber) {
        this.licenseNumber = licenseNumber;
    }

    public String getHospitalEmail() {
        return hospitalEmail;
    }

    public void setHospitalEmail(String hospitalEmail) {
        this.hospitalEmail = hospitalEmail;
        this.email = hospitalEmail; // Sync with email field
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
        this.hospitalEmail = email; // Sync with hospitalEmail field
    }

    public String getHospitalPhone() {
        return hospitalPhone;
    }

    public void setHospitalPhone(String hospitalPhone) {
        this.hospitalPhone = hospitalPhone;
        this.phoneNumber = hospitalPhone; // Sync with phone_number field
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
        this.hospitalPhone = phoneNumber; // Sync with hospitalPhone field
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

    public String getFullAddress() {
        return fullAddress;
    }

    public void setFullAddress(String fullAddress) {
        this.fullAddress = fullAddress;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getHospitalLicensePath() {
        return hospitalLicensePath;
    }

    public void setHospitalLicensePath(String hospitalLicensePath) {
        this.hospitalLicensePath = hospitalLicensePath;
    }

    public String getContactPersonIdPath() {
        return contactPersonIdPath;
    }

    public void setContactPersonIdPath(String contactPersonIdPath) {
        this.contactPersonIdPath = contactPersonIdPath;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean isActive) {
        this.isActive = isActive;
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

    public LocalDateTime getRegisteredAt() {
        return registeredAt;
    }

    public void setRegisteredAt(LocalDateTime registeredAt) {
        this.registeredAt = registeredAt;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }
}

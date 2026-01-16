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
@Table(name = "donation_history")
public class DonationHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Hospital Reference
    @Column(name = "hospital_id", nullable = false)
    private Long hospitalId;

    // Donor Information
    @Column(name = "donor_type", nullable = false)
    private String donorType; // "SYSTEM_USER", "HOSPITAL_DONOR", "WALK_IN"

    @Column(name = "donor_id")
    private Long donorId; // Reference to User or HospitalDonor

    @Column(name = "donor_name", nullable = false)
    private String donorName;

    @Column(name = "donor_phone", nullable = false)
    private String donorPhone;

    @Column(name = "donor_blood_group", nullable = false)
    private String donorBloodGroup;

    @Column(name = "donor_age")
    private Integer donorAge;

    @Column(name = "donor_gender")
    private String donorGender;

    // Donation Details
    @Column(name = "donation_date", nullable = false)
    private LocalDate donationDate;

    @Column(name = "donation_time")
    private String donationTime;

    @Column(name = "units_collected", nullable = false)
    private Integer unitsCollected;

    @Column(name = "blood_component")
    private String bloodComponent; // "Whole Blood", "Plasma", "Platelets", "RBC"

    // Medical Tests
    @Column(name = "hemoglobin_level")
    private String hemoglobinLevel;

    @Column(name = "blood_pressure")
    private String bloodPressure;

    @Column(name = "weight_kg")
    private Integer weightKg;

    @Column(name = "temperature")
    private String temperature;

    @Column(name = "medical_notes", columnDefinition = "TEXT")
    private String medicalNotes;

    // Purpose & Association
    @Column(name = "blood_request_id")
    private Long bloodRequestId;

    @Column(name = "patient_name")
    private String patientName;

    @Column(name = "purpose", columnDefinition = "TEXT")
    private String purpose;

    // Staff & Processing
    @Column(name = "collected_by")
    private String collectedBy; // Staff name who collected

    @Column(name = "staff_designation")
    private String staffDesignation;

    @Column(name = "processing_status")
    private String processingStatus; // "COLLECTED", "TESTED", "PROCESSED", "STORED", "USED"

    @Column(name = "storage_location")
    private String storageLocation;

    // Next Donation
    @Column(name = "next_eligible_date")
    private LocalDate nextEligibleDate; // 3 months later for males, 4 months for females

    // Additional Information
    @Column(name = "adverse_reaction")
    private String adverseReaction; // Any complications

    @Column(name = "donor_feedback", columnDefinition = "TEXT")
    private String donorFeedback;

    @Column(name = "remarks", columnDefinition = "TEXT")
    private String remarks;

    // Metadata
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "created_by")
    private String createdBy;

    // Constructors
    public DonationHistory() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.processingStatus = "COLLECTED";
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getHospitalId() {
        return hospitalId;
    }

    public void setHospitalId(Long hospitalId) {
        this.hospitalId = hospitalId;
    }

    public String getDonorType() {
        return donorType;
    }

    public void setDonorType(String donorType) {
        this.donorType = donorType;
    }

    public Long getDonorId() {
        return donorId;
    }

    public void setDonorId(Long donorId) {
        this.donorId = donorId;
    }

    public String getDonorName() {
        return donorName;
    }

    public void setDonorName(String donorName) {
        this.donorName = donorName;
    }

    public String getDonorPhone() {
        return donorPhone;
    }

    public void setDonorPhone(String donorPhone) {
        this.donorPhone = donorPhone;
    }

    public String getDonorBloodGroup() {
        return donorBloodGroup;
    }

    public void setDonorBloodGroup(String donorBloodGroup) {
        this.donorBloodGroup = donorBloodGroup;
    }

    public Integer getDonorAge() {
        return donorAge;
    }

    public void setDonorAge(Integer donorAge) {
        this.donorAge = donorAge;
    }

    public String getDonorGender() {
        return donorGender;
    }

    public void setDonorGender(String donorGender) {
        this.donorGender = donorGender;
    }

    public LocalDate getDonationDate() {
        return donationDate;
    }

    public void setDonationDate(LocalDate donationDate) {
        this.donationDate = donationDate;
    }

    public String getDonationTime() {
        return donationTime;
    }

    public void setDonationTime(String donationTime) {
        this.donationTime = donationTime;
    }

    public Integer getUnitsCollected() {
        return unitsCollected;
    }

    public void setUnitsCollected(Integer unitsCollected) {
        this.unitsCollected = unitsCollected;
    }

    public String getBloodComponent() {
        return bloodComponent;
    }

    public void setBloodComponent(String bloodComponent) {
        this.bloodComponent = bloodComponent;
    }

    public String getHemoglobinLevel() {
        return hemoglobinLevel;
    }

    public void setHemoglobinLevel(String hemoglobinLevel) {
        this.hemoglobinLevel = hemoglobinLevel;
    }

    public String getBloodPressure() {
        return bloodPressure;
    }

    public void setBloodPressure(String bloodPressure) {
        this.bloodPressure = bloodPressure;
    }

    public Integer getWeightKg() {
        return weightKg;
    }

    public void setWeightKg(Integer weightKg) {
        this.weightKg = weightKg;
    }

    public String getTemperature() {
        return temperature;
    }

    public void setTemperature(String temperature) {
        this.temperature = temperature;
    }

    public String getMedicalNotes() {
        return medicalNotes;
    }

    public void setMedicalNotes(String medicalNotes) {
        this.medicalNotes = medicalNotes;
    }

    public Long getBloodRequestId() {
        return bloodRequestId;
    }

    public void setBloodRequestId(Long bloodRequestId) {
        this.bloodRequestId = bloodRequestId;
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public String getPurpose() {
        return purpose;
    }

    public void setPurpose(String purpose) {
        this.purpose = purpose;
    }

    public String getCollectedBy() {
        return collectedBy;
    }

    public void setCollectedBy(String collectedBy) {
        this.collectedBy = collectedBy;
    }

    public String getStaffDesignation() {
        return staffDesignation;
    }

    public void setStaffDesignation(String staffDesignation) {
        this.staffDesignation = staffDesignation;
    }

    public String getProcessingStatus() {
        return processingStatus;
    }

    public void setProcessingStatus(String processingStatus) {
        this.processingStatus = processingStatus;
    }

    public String getStorageLocation() {
        return storageLocation;
    }

    public void setStorageLocation(String storageLocation) {
        this.storageLocation = storageLocation;
    }

    public LocalDate getNextEligibleDate() {
        return nextEligibleDate;
    }

    public void setNextEligibleDate(LocalDate nextEligibleDate) {
        this.nextEligibleDate = nextEligibleDate;
    }

    public String getAdverseReaction() {
        return adverseReaction;
    }

    public void setAdverseReaction(String adverseReaction) {
        this.adverseReaction = adverseReaction;
    }

    public String getDonorFeedback() {
        return donorFeedback;
    }

    public void setDonorFeedback(String donorFeedback) {
        this.donorFeedback = donorFeedback;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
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

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}

package com.LifeSaverBD.BMS.entity;

import java.time.LocalDateTime;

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

/**
 * Entity to track when a donor wants to fulfill a blood request This creates a
 * connection between a Blood Request and a potential Donor
 */
@Entity
@Table(name = "blood_donation_requests")
public class BloodDonationRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // The blood request that needs blood
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "blood_request_id", nullable = false)
    private BloodRequest bloodRequest;

    // The donor who wants to donate
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "donor_user_id", nullable = false)
    private User donorUser;

    // Status of this donation offer
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DonationOfferStatus status = DonationOfferStatus.PENDING;

    // Donor's message to the requester
    @Column(columnDefinition = "TEXT")
    private String message;

    // Contact information shared
    @Column(name = "donor_phone")
    private String donorPhone;

    @Column(name = "donor_location")
    private String donorLocation;

    // When they can donate
    @Column(name = "available_from")
    private LocalDateTime availableFrom;

    @Column(name = "available_until")
    private LocalDateTime availableUntil;

    // Confirmation details (when donation happens)
    @Column(name = "donation_date")
    private LocalDateTime donationDate;

    @Column(name = "units_donated")
    private Integer unitsDonated;

    @Column(name = "donation_location")
    private String donationLocation;

    @Column(name = "confirmation_notes", columnDefinition = "TEXT")
    private String confirmationNotes;

    // Who confirmed (requester confirms that donation was completed)
    @Column(name = "confirmed_by_user_id")
    private Long confirmedByUserId;

    @Column(name = "confirmed_at")
    private LocalDateTime confirmedAt;

    // Rejection reason (if requester rejects this donor)
    @Column(name = "rejection_reason", columnDefinition = "TEXT")
    private String rejectionReason;

    @Column(name = "rejected_at")
    private LocalDateTime rejectedAt;

    // Timestamps
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Enum for donation offer status
    public enum DonationOfferStatus {
        PENDING, // Donor offered, waiting for requester's response
        ACCEPTED, // Requester accepted this donor
        CONFIRMED, // Donation completed and confirmed
        REJECTED, // Requester rejected this donor
        CANCELLED       // Donor cancelled their offer
    }

    // Constructors
    public BloodDonationRequest() {
    }

    public BloodDonationRequest(BloodRequest bloodRequest, User donorUser) {
        this.bloodRequest = bloodRequest;
        this.donorUser = donorUser;
        this.status = DonationOfferStatus.PENDING;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public BloodRequest getBloodRequest() {
        return bloodRequest;
    }

    public void setBloodRequest(BloodRequest bloodRequest) {
        this.bloodRequest = bloodRequest;
    }

    public User getDonorUser() {
        return donorUser;
    }

    public void setDonorUser(User donorUser) {
        this.donorUser = donorUser;
    }

    public DonationOfferStatus getStatus() {
        return status;
    }

    public void setStatus(DonationOfferStatus status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getDonorPhone() {
        return donorPhone;
    }

    public void setDonorPhone(String donorPhone) {
        this.donorPhone = donorPhone;
    }

    public String getDonorLocation() {
        return donorLocation;
    }

    public void setDonorLocation(String donorLocation) {
        this.donorLocation = donorLocation;
    }

    public LocalDateTime getAvailableFrom() {
        return availableFrom;
    }

    public void setAvailableFrom(LocalDateTime availableFrom) {
        this.availableFrom = availableFrom;
    }

    public LocalDateTime getAvailableUntil() {
        return availableUntil;
    }

    public void setAvailableUntil(LocalDateTime availableUntil) {
        this.availableUntil = availableUntil;
    }

    public LocalDateTime getDonationDate() {
        return donationDate;
    }

    public void setDonationDate(LocalDateTime donationDate) {
        this.donationDate = donationDate;
    }

    public Integer getUnitsDonated() {
        return unitsDonated;
    }

    public void setUnitsDonated(Integer unitsDonated) {
        this.unitsDonated = unitsDonated;
    }

    public String getDonationLocation() {
        return donationLocation;
    }

    public void setDonationLocation(String donationLocation) {
        this.donationLocation = donationLocation;
    }

    public String getConfirmationNotes() {
        return confirmationNotes;
    }

    public void setConfirmationNotes(String confirmationNotes) {
        this.confirmationNotes = confirmationNotes;
    }

    public Long getConfirmedByUserId() {
        return confirmedByUserId;
    }

    public void setConfirmedByUserId(Long confirmedByUserId) {
        this.confirmedByUserId = confirmedByUserId;
    }

    public LocalDateTime getConfirmedAt() {
        return confirmedAt;
    }

    public void setConfirmedAt(LocalDateTime confirmedAt) {
        this.confirmedAt = confirmedAt;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    public void setRejectionReason(String rejectionReason) {
        this.rejectionReason = rejectionReason;
    }

    public LocalDateTime getRejectedAt() {
        return rejectedAt;
    }

    public void setRejectedAt(LocalDateTime rejectedAt) {
        this.rejectedAt = rejectedAt;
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

    // Helper methods
    public boolean isPending() {
        return status == DonationOfferStatus.PENDING;
    }

    public boolean isAccepted() {
        return status == DonationOfferStatus.ACCEPTED;
    }

    public boolean isConfirmed() {
        return status == DonationOfferStatus.CONFIRMED;
    }

    public boolean isRejected() {
        return status == DonationOfferStatus.REJECTED;
    }

    public boolean isCancelled() {
        return status == DonationOfferStatus.CANCELLED;
    }

    public void accept() {
        this.status = DonationOfferStatus.ACCEPTED;
    }

    public void confirm(Long confirmedByUserId, Integer unitsDonated, String notes) {
        this.status = DonationOfferStatus.CONFIRMED;
        this.confirmedByUserId = confirmedByUserId;
        this.confirmedAt = LocalDateTime.now();
        this.donationDate = LocalDateTime.now();
        this.unitsDonated = unitsDonated;
        this.confirmationNotes = notes;
    }

    public void reject(String reason) {
        this.status = DonationOfferStatus.REJECTED;
        this.rejectionReason = reason;
        this.rejectedAt = LocalDateTime.now();
    }

    public void cancel() {
        this.status = DonationOfferStatus.CANCELLED;
    }
}

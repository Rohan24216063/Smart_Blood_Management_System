package com.LifeSaverBD.BMS.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

@Entity
@Table(name = "blood_inventory")
public class BloodInventory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "hospital_id", nullable = false)
    private Long hospitalId;

    @Column(name = "blood_group", nullable = false, length = 5)
    private String bloodGroup;

    @Column(name = "units_available", nullable = false)
    private Integer unitsAvailable = 0;

    @Column(name = "units_reserved", nullable = false)
    private Integer unitsReserved = 0;

    @Column(name = "minimum_required", nullable = false)
    private Integer minimumRequired = 10;

    @Column(name = "last_updated")
    private LocalDateTime lastUpdated;

    @Column(name = "expiry_within_week")
    private Integer expiryWithinWeek = 0;

    @Column(name = "expiry_within_month")
    private Integer expiryWithinMonth = 0;

    @PreUpdate
    protected void onUpdate() {
        lastUpdated = LocalDateTime.now();
    }

    // Constructors
    public BloodInventory() {
        this.lastUpdated = LocalDateTime.now();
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

    public String getBloodGroup() {
        return bloodGroup;
    }

    public void setBloodGroup(String bloodGroup) {
        this.bloodGroup = bloodGroup;
    }

    public Integer getUnitsAvailable() {
        return unitsAvailable;
    }

    public void setUnitsAvailable(Integer unitsAvailable) {
        this.unitsAvailable = unitsAvailable;
    }

    public Integer getUnitsReserved() {
        return unitsReserved;
    }

    public void setUnitsReserved(Integer unitsReserved) {
        this.unitsReserved = unitsReserved;
    }

    public Integer getMinimumRequired() {
        return minimumRequired;
    }

    public void setMinimumRequired(Integer minimumRequired) {
        this.minimumRequired = minimumRequired;
    }

    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(LocalDateTime lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    public Integer getExpiryWithinWeek() {
        return expiryWithinWeek;
    }

    public void setExpiryWithinWeek(Integer expiryWithinWeek) {
        this.expiryWithinWeek = expiryWithinWeek;
    }

    public Integer getExpiryWithinMonth() {
        return expiryWithinMonth;
    }

    public void setExpiryWithinMonth(Integer expiryWithinMonth) {
        this.expiryWithinMonth = expiryWithinMonth;
    }

    // Helper methods
    public Integer getTotalUnits() {
        return unitsAvailable + unitsReserved;
    }

    public String getStatus() {
        if (unitsAvailable < minimumRequired / 2) {
            return "CRITICAL";
        } else if (unitsAvailable < minimumRequired) {
            return "LOW";
        } else if (unitsAvailable >= minimumRequired * 2) {
            return "EXCELLENT";
        } else {
            return "GOOD";
        }
    }
}

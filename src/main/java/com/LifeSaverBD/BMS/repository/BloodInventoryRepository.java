package com.LifeSaverBD.BMS.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.LifeSaverBD.BMS.entity.BloodInventory;

@Repository
public interface BloodInventoryRepository extends JpaRepository<BloodInventory, Long> {

    List<BloodInventory> findByHospitalIdOrderByBloodGroup(Long hospitalId);

    Optional<BloodInventory> findByHospitalIdAndBloodGroup(Long hospitalId, String bloodGroup);

    @Query("SELECT SUM(bi.unitsAvailable) FROM BloodInventory bi WHERE bi.hospitalId = :hospitalId")
    Integer getTotalUnitsAvailableByHospitalId(Long hospitalId);

    @Query("SELECT SUM(bi.unitsReserved) FROM BloodInventory bi WHERE bi.hospitalId = :hospitalId")
    Integer getTotalUnitsReservedByHospitalId(Long hospitalId);

    @Query("SELECT COUNT(bi) FROM BloodInventory bi WHERE bi.hospitalId = :hospitalId AND bi.unitsAvailable < bi.minimumRequired")
    Long countLowStockByHospitalId(Long hospitalId);

    @Query("SELECT SUM(bi.expiryWithinWeek) FROM BloodInventory bi WHERE bi.hospitalId = :hospitalId")
    Integer getTotalExpiringWithinWeekByHospitalId(Long hospitalId);
}

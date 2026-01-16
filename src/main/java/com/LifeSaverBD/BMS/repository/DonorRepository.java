package com.LifeSaverBD.BMS.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.LifeSaverBD.BMS.entity.Donor;

@Repository
public interface DonorRepository extends JpaRepository<Donor, Long> {
    List<Donor> findTop10ByIsActiveTrueOrderByDonationCountDesc();
    
    Optional<Donor> findByUserId(Long userId);
    
    Optional<Donor> findByDonorId(String donorId);
    
    List<Donor> findByBloodGroupAndIsActiveTrue(String bloodGroup);
    
    List<Donor> findByDistrictAndIsActiveTrue(String district);
    
    List<Donor> findByBloodGroupAndDistrictAndIsActiveTrue(String bloodGroup, String district);
    
    List<Donor> findByVerifiedTrueAndIsActiveTrueOrderByDonationCountDesc();
    
    List<Donor> findByIsActiveTrue();
    
    List<Donor> findByBloodGroupAndAvailabilityStatusAndIsActiveTrue(String bloodGroup, String availabilityStatus);
}

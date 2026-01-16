package com.LifeSaverBD.BMS.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.LifeSaverBD.BMS.entity.HospitalDonor;

@Repository
public interface HospitalDonorRepository extends JpaRepository<HospitalDonor, Long> {

    // Find all donors for a specific hospital
    List<HospitalDonor> findByHospitalIdAndIsActiveTrue(Long hospitalId);

    // Find all donors for a specific hospital (including inactive)
    List<HospitalDonor> findByHospitalId(Long hospitalId);

    // Find by donor ID
    Optional<HospitalDonor> findByDonorId(String donorId);

    // Find by blood group for a hospital
    List<HospitalDonor> findByHospitalIdAndBloodGroupAndIsActiveTrue(Long hospitalId, String bloodGroup);

    // Find available donors
    @Query("SELECT hd FROM HospitalDonor hd WHERE hd.hospitalId = :hospitalId AND hd.isActive = true AND hd.availabilityStatus = 'available'")
    List<HospitalDonor> findAvailableDonorsByHospital(@Param("hospitalId") Long hospitalId);

    // Count donors by hospital
    Long countByHospitalId(Long hospitalId);

    // Count active donors by hospital
    Long countByHospitalIdAndIsActiveTrue(Long hospitalId);

    // Search donors by name or phone
    @Query("SELECT hd FROM HospitalDonor hd WHERE hd.hospitalId = :hospitalId AND hd.isActive = true AND (LOWER(hd.fullName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR hd.phoneNumber LIKE CONCAT('%', :keyword, '%'))")
    List<HospitalDonor> searchDonors(@Param("hospitalId") Long hospitalId, @Param("keyword") String keyword);

    // Find donors by blood group and district
    @Query("SELECT hd FROM HospitalDonor hd WHERE hd.hospitalId = :hospitalId AND hd.bloodGroup = :bloodGroup AND hd.district = :district AND hd.isActive = true")
    List<HospitalDonor> findByHospitalAndBloodGroupAndDistrict(@Param("hospitalId") Long hospitalId, @Param("bloodGroup") String bloodGroup, @Param("district") String district);
}

package com.LifeSaverBD.BMS.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.LifeSaverBD.BMS.entity.Hospital;
import com.LifeSaverBD.BMS.entity.User;

@Repository
public interface HospitalRepository extends JpaRepository<Hospital, Long> {

    Optional<Hospital> findByHospitalEmail(String hospitalEmail);

    Optional<Hospital> findByUser(User user);

    boolean existsByHospitalEmail(String hospitalEmail);
}

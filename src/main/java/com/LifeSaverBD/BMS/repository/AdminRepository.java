package com.LifeSaverBD.BMS.repository;

import com.LifeSaverBD.BMS.entity.Admin;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AdminRepository extends JpaRepository<Admin, Long> {

    Optional<Admin> findByEmail(String email);

    Optional<Admin> findByEmailAndActive(String email, Boolean active);

    boolean existsByEmail(String email);
}

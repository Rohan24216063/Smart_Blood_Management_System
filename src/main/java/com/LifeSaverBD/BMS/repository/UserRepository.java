package com.LifeSaverBD.BMS.repository;

import com.LifeSaverBD.BMS.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    Optional<User> findByEmail(String email);
    
    Optional<User> findByResetToken(String resetToken);
    
    Optional<User> findByResetTokenAndResetTokenExpiryAfter(String resetToken, LocalDateTime currentTime);
    
    boolean existsByEmail(String email);
}

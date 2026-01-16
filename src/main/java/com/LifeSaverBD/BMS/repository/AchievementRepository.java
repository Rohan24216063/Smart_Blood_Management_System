package com.LifeSaverBD.BMS.repository;

import com.LifeSaverBD.BMS.entity.Achievement;
import com.LifeSaverBD.BMS.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AchievementRepository extends JpaRepository<Achievement, Long> {
    
    // Get all achievements for a user
    List<Achievement> findByUserOrderByEarnedAtDesc(User user);
    
    // Count achievements
    Long countByUser(User user);
    
    // Check if user has specific achievement
    boolean existsByUserAndAchievementType(User user, String achievementType);
}

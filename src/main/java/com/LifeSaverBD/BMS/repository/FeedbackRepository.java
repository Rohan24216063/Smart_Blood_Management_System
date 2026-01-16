package com.LifeSaverBD.BMS.repository;

import com.LifeSaverBD.BMS.entity.Feedback;
import com.LifeSaverBD.BMS.entity.FeedbackType;
import com.LifeSaverBD.BMS.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface FeedbackRepository extends JpaRepository<Feedback, Long> {
    
    // Find all feedbacks by user
    List<Feedback> findByUserOrderByCreatedAtDesc(User user);
    
    // Find by type
    List<Feedback> findByTypeOrderByCreatedAtDesc(FeedbackType type);
    
    // Find approved feedbacks
    List<Feedback> findByIsApprovedTrueOrderByCreatedAtDesc();
    
    // Find published testimonials
    List<Feedback> findByIsPublishedTrueOrderByCreatedAtDesc();
    
    // Find by rating
    List<Feedback> findByRatingGreaterThanEqualOrderByCreatedAtDesc(Integer rating);
    
    // Find by sentiment
    List<Feedback> findBySentimentOrderByCreatedAtDesc(String sentiment);
    
    // Count by type
    long countByType(FeedbackType type);
    
    // Count approved
    long countByIsApprovedTrue();
    
    // Count published
    long countByIsPublishedTrue();
    
    // Average rating by type
    @Query("SELECT AVG(f.rating) FROM Feedback f WHERE f.type = ?1")
    Double getAverageRatingByType(FeedbackType type);
    
    // Average donor behavior rating
    @Query("SELECT AVG(f.donorBehaviorRating) FROM Feedback f WHERE f.type = 'RECIPIENT' AND f.donorBehaviorRating IS NOT NULL")
    Double getAverageDonorBehaviorRating();
    
    // Average hospital rating
    @Query("SELECT AVG(f.hospitalRating) FROM Feedback f WHERE f.hospitalRating IS NOT NULL")
    Double getAverageHospitalRating();
    
    // Count feedbacks created in a date range
    long countByCreatedAtBetween(LocalDateTime start, LocalDateTime end);
    
    // Find recent feedbacks (limit)
    List<Feedback> findTop10ByIsApprovedTrueOrderByCreatedAtDesc();
    
    // Find high-rated feedbacks for testimonials
    List<Feedback> findTop20ByRatingGreaterThanEqualAndIsApprovedTrueOrderByCreatedAtDesc(Integer rating);
    
    // Count positive responses for donors
    @Query("SELECT COUNT(f) FROM Feedback f WHERE f.type = 'DONOR' AND f.wouldDonateAgain = true")
    long countWouldDonateAgain();
    
    // Count positive responses for recipients
    @Query("SELECT COUNT(f) FROM Feedback f WHERE f.type = 'RECIPIENT' AND f.wouldRecommend = true")
    long countWouldRecommend();
    
    // Get sentiment distribution
    @Query("SELECT f.sentiment, COUNT(f) FROM Feedback f WHERE f.sentiment IS NOT NULL GROUP BY f.sentiment")
    List<Object[]> getSentimentDistribution();
}

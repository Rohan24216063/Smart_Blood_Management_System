package com.LifeSaverBD.BMS.service;

import com.LifeSaverBD.BMS.entity.Feedback;
import com.LifeSaverBD.BMS.entity.FeedbackType;
import com.LifeSaverBD.BMS.entity.User;
import com.LifeSaverBD.BMS.repository.FeedbackRepository;
import com.LifeSaverBD.BMS.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class FeedbackService {
    
    @Autowired
    private FeedbackRepository feedbackRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    /**
     * Submit new feedback
     */
    public Feedback submitFeedback(Feedback feedback) {
        // Analyze sentiment using AI-like logic
        String sentiment = analyzeSentiment(feedback.getExperience(), feedback.getRating());
        feedback.setSentiment(sentiment);
        
        // Auto-approve high-rated feedbacks (5 stars)
        if (feedback.getRating() >= 5) {
            feedback.setIsApproved(true);
        }
        
        return feedbackRepository.save(feedback);
    }
    
    /**
     * AI-based Sentiment Analysis
     * Analyzes text and rating to determine POSITIVE, NEGATIVE, or NEUTRAL sentiment
     */
    private String analyzeSentiment(String text, Integer rating) {
        if (text == null || text.trim().isEmpty()) {
            // Base on rating only
            if (rating >= 4) return "POSITIVE";
            if (rating <= 2) return "NEGATIVE";
            return "NEUTRAL";
        }
        
        String lowerText = text.toLowerCase();
        
        // Positive keywords (Bengali and English)
        String[] positiveKeywords = {
            "ভাল", "ভালো", "সুন্দর", "দারুণ", "চমৎকার", "অসাধারণ", "excellent", "good", "great", 
            "wonderful", "amazing", "helpful", "kind", "thank", "ধন্যবাদ", "সাহায্য", "উত্তম",
            "perfect", "best", "love", "recommend", "satisfied", "happy", "pleased"
        };
        
        // Negative keywords (Bengali and English)
        String[] negativeKeywords = {
            "খারাপ", "বাজে", "দুর্বল", "poor", "bad", "terrible", "worst", "disappointing",
            "রুড", "অসভ্য", "দেরি", "delay", "slow", "rude", "unhelpful", "problem", "issue",
            "না", "নেই", "complaint", "dissatisfied", "angry", "frustrated"
        };
        
        int positiveCount = 0;
        int negativeCount = 0;
        
        for (String keyword : positiveKeywords) {
            if (lowerText.contains(keyword)) {
                positiveCount++;
            }
        }
        
        for (String keyword : negativeKeywords) {
            if (lowerText.contains(keyword)) {
                negativeCount++;
            }
        }
        
        // Combine text analysis with rating
        int sentimentScore = (positiveCount - negativeCount) + (rating - 3);
        
        if (sentimentScore >= 2) return "POSITIVE";
        if (sentimentScore <= -2) return "NEGATIVE";
        return "NEUTRAL";
    }
    
    /**
     * Get feedback statistics for dashboard
     */
    public Map<String, Object> getFeedbackStats() {
        Map<String, Object> stats = new HashMap<>();
        
        // Total counts
        long totalFeedbacks = feedbackRepository.count();
        long donorFeedbacks = feedbackRepository.countByType(FeedbackType.DONOR);
        long recipientFeedbacks = feedbackRepository.countByType(FeedbackType.RECIPIENT);
        long approvedFeedbacks = feedbackRepository.countByIsApprovedTrue();
        long publishedTestimonials = feedbackRepository.countByIsPublishedTrue();
        
        stats.put("totalFeedbacks", totalFeedbacks);
        stats.put("donorFeedbacks", donorFeedbacks);
        stats.put("recipientFeedbacks", recipientFeedbacks);
        stats.put("approvedFeedbacks", approvedFeedbacks);
        stats.put("publishedTestimonials", publishedTestimonials);
        
        // Average ratings
        Double avgDonorRating = feedbackRepository.getAverageRatingByType(FeedbackType.DONOR);
        Double avgRecipientRating = feedbackRepository.getAverageRatingByType(FeedbackType.RECIPIENT);
        Double avgDonorBehavior = feedbackRepository.getAverageDonorBehaviorRating();
        Double avgHospitalRating = feedbackRepository.getAverageHospitalRating();
        
        stats.put("avgDonorRating", avgDonorRating != null ? Math.round(avgDonorRating * 10.0) / 10.0 : 0.0);
        stats.put("avgRecipientRating", avgRecipientRating != null ? Math.round(avgRecipientRating * 10.0) / 10.0 : 0.0);
        stats.put("avgDonorBehavior", avgDonorBehavior != null ? Math.round(avgDonorBehavior * 10.0) / 10.0 : 0.0);
        stats.put("avgHospitalRating", avgHospitalRating != null ? Math.round(avgHospitalRating * 10.0) / 10.0 : 0.0);
        
        // Positive responses
        long wouldDonateAgain = feedbackRepository.countWouldDonateAgain();
        long wouldRecommend = feedbackRepository.countWouldRecommend();
        
        stats.put("wouldDonateAgain", wouldDonateAgain);
        stats.put("wouldRecommend", wouldRecommend);
        
        // Calculate percentages
        if (donorFeedbacks > 0) {
            stats.put("wouldDonateAgainPercent", Math.round((wouldDonateAgain * 100.0 / donorFeedbacks)));
        } else {
            stats.put("wouldDonateAgainPercent", 0);
        }
        
        if (recipientFeedbacks > 0) {
            stats.put("wouldRecommendPercent", Math.round((wouldRecommend * 100.0 / recipientFeedbacks)));
        } else {
            stats.put("wouldRecommendPercent", 0);
        }
        
        // Sentiment distribution
        List<Object[]> sentimentData = feedbackRepository.getSentimentDistribution();
        Map<String, Long> sentimentMap = new HashMap<>();
        sentimentMap.put("POSITIVE", 0L);
        sentimentMap.put("NEGATIVE", 0L);
        sentimentMap.put("NEUTRAL", 0L);
        
        for (Object[] row : sentimentData) {
            String sentiment = (String) row[0];
            Long count = (Long) row[1];
            sentimentMap.put(sentiment, count);
        }
        
        stats.put("sentimentDistribution", sentimentMap);
        
        // This month feedback count
        LocalDateTime monthStart = YearMonth.now().atDay(1).atStartOfDay();
        LocalDateTime monthEnd = YearMonth.now().atEndOfMonth().atTime(23, 59, 59);
        long thisMonthCount = feedbackRepository.countByCreatedAtBetween(monthStart, monthEnd);
        
        stats.put("thisMonthFeedbacks", thisMonthCount);
        
        return stats;
    }
    
    /**
     * Get all approved feedbacks with optional filtering
     */
    public List<Map<String, Object>> getApprovedFeedbacks(String type, Integer minRating) {
        List<Feedback> feedbacks;
        
        if (type != null && !type.isEmpty() && !type.equals("ALL")) {
            FeedbackType feedbackType = FeedbackType.valueOf(type);
            feedbacks = feedbackRepository.findByTypeOrderByCreatedAtDesc(feedbackType);
        } else {
            feedbacks = feedbackRepository.findByIsApprovedTrueOrderByCreatedAtDesc();
        }
        
        return feedbacks.stream()
            .filter(f -> f.getIsApproved())
            .filter(f -> minRating == null || f.getRating() >= minRating)
            .map(this::convertToFeedbackData)
            .collect(Collectors.toList());
    }
    
    /**
     * Get published testimonials for public display
     */
    public List<Map<String, Object>> getTestimonials(int limit) {
        List<Feedback> testimonials = feedbackRepository
            .findTop20ByRatingGreaterThanEqualAndIsApprovedTrueOrderByCreatedAtDesc(4);
        
        return testimonials.stream()
            .limit(limit)
            .map(this::convertToTestimonialData)
            .collect(Collectors.toList());
    }
    
    /**
     * Get recent feedbacks
     */
    public List<Map<String, Object>> getRecentFeedbacks() {
        List<Feedback> feedbacks = feedbackRepository.findTop10ByIsApprovedTrueOrderByCreatedAtDesc();
        
        return feedbacks.stream()
            .map(this::convertToFeedbackData)
            .collect(Collectors.toList());
    }
    
    /**
     * Approve feedback (for admin)
     */
    public Feedback approveFeedback(Long feedbackId) {
        Optional<Feedback> feedbackOpt = feedbackRepository.findById(feedbackId);
        if (feedbackOpt.isPresent()) {
            Feedback feedback = feedbackOpt.get();
            feedback.setIsApproved(true);
            return feedbackRepository.save(feedback);
        }
        return null;
    }
    
    /**
     * Publish feedback as testimonial
     */
    public Feedback publishAsTestimonial(Long feedbackId) {
        Optional<Feedback> feedbackOpt = feedbackRepository.findById(feedbackId);
        if (feedbackOpt.isPresent()) {
            Feedback feedback = feedbackOpt.get();
            feedback.setIsApproved(true);
            feedback.setIsPublished(true);
            return feedbackRepository.save(feedback);
        }
        return null;
    }
    
    /**
     * Get monthly feedback trend (last 6 months)
     */
    public Map<String, Object> getMonthlyTrend() {
        List<String> months = new ArrayList<>();
        List<Long> counts = new ArrayList<>();
        
        for (int i = 5; i >= 0; i--) {
            YearMonth month = YearMonth.now().minusMonths(i);
            LocalDateTime start = month.atDay(1).atStartOfDay();
            LocalDateTime end = month.atEndOfMonth().atTime(23, 59, 59);
            
            long count = feedbackRepository.countByCreatedAtBetween(start, end);
            
            months.add(month.getMonth().toString().substring(0, 3));
            counts.add(count);
        }
        
        Map<String, Object> trend = new HashMap<>();
        trend.put("months", months);
        trend.put("counts", counts);
        
        return trend;
    }
    
    /**
     * Convert Feedback entity to data map
     */
    private Map<String, Object> convertToFeedbackData(Feedback feedback) {
        Map<String, Object> data = new HashMap<>();
        
        data.put("id", feedback.getId());
        data.put("type", feedback.getType().name());
        data.put("experience", feedback.getExperience());
        data.put("rating", feedback.getRating());
        data.put("sentiment", feedback.getSentiment());
        data.put("isAnonymous", feedback.getIsAnonymous());
        data.put("createdAt", feedback.getCreatedAt().toString());
        
        // User info (hide if anonymous)
        if (!feedback.getIsAnonymous()) {
            data.put("userName", feedback.getUser().getName());
            data.put("userPhoto", feedback.getUser().getProfilePhotoUrl());
        } else {
            data.put("userName", "Anonymous User");
            data.put("userPhoto", null);
        }
        
        // Type-specific fields
        if (feedback.getType() == FeedbackType.RECIPIENT) {
            data.put("donorBehaviorRating", feedback.getDonorBehaviorRating());
            data.put("hospitalRating", feedback.getHospitalRating());
            data.put("wouldRecommend", feedback.getWouldRecommend());
        } else {
            data.put("wouldDonateAgain", feedback.getWouldDonateAgain());
        }
        
        data.put("improvementSuggestion", feedback.getImprovementSuggestion());
        
        return data;
    }
    
    /**
     * Convert Feedback to testimonial format
     */
    private Map<String, Object> convertToTestimonialData(Feedback feedback) {
        Map<String, Object> data = new HashMap<>();
        
        data.put("id", feedback.getId());
        data.put("text", feedback.getExperience());
        data.put("rating", feedback.getRating());
        data.put("type", feedback.getType().name());
        
        if (!feedback.getIsAnonymous()) {
            data.put("author", feedback.getUser().getName());
            data.put("authorPhoto", feedback.getUser().getProfilePhotoUrl());
        } else {
            if (feedback.getType() == FeedbackType.DONOR) {
                data.put("author", "Anonymous Donor");
            } else {
                data.put("author", "Anonymous Recipient");
            }
            data.put("authorPhoto", null);
        }
        
        data.put("date", feedback.getCreatedAt().toString());
        
        return data;
    }
}

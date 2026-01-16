package com.LifeSaverBD.BMS.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "feedbacks")
public class Feedback {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private FeedbackType type; // DONOR or RECIPIENT
    
    @Column(length = 2000)
    private String experience;
    
    @Column(nullable = false)
    private Integer rating; // 1-5 stars
    
    private Integer donorBehaviorRating; // For recipient feedback
    
    private Integer hospitalRating; // For recipient feedback
    
    @Column(length = 1000)
    private String improvementSuggestion;
    
    private Boolean wouldDonateAgain; // For donor feedback
    
    private Boolean wouldRecommend; // For recipient feedback
    
    private String requestId; // Optional reference to blood request
    
    private String recipientName; // Optional
    
    @Column(nullable = false)
    private Boolean isAnonymous = false;
    
    @Column(nullable = false)
    private Boolean isApproved = false; // Moderation
    
    @Column(nullable = false)
    private Boolean isPublished = false; // Published as testimonial
    
    private String sentiment; // POSITIVE, NEGATIVE, NEUTRAL (AI-based)
    
    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();
    
    @Column(name = "approved_at")
    private LocalDateTime approvedAt;
    
    // Constructors
    public Feedback() {}
    
    public Feedback(User user, FeedbackType type, String experience, Integer rating) {
        this.user = user;
        this.type = type;
        this.experience = experience;
        this.rating = rating;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public User getUser() {
        return user;
    }
    
    public void setUser(User user) {
        this.user = user;
    }
    
    public FeedbackType getType() {
        return type;
    }
    
    public void setType(FeedbackType type) {
        this.type = type;
    }
    
    public String getExperience() {
        return experience;
    }
    
    public void setExperience(String experience) {
        this.experience = experience;
    }
    
    public Integer getRating() {
        return rating;
    }
    
    public void setRating(Integer rating) {
        this.rating = rating;
    }
    
    public Integer getDonorBehaviorRating() {
        return donorBehaviorRating;
    }
    
    public void setDonorBehaviorRating(Integer donorBehaviorRating) {
        this.donorBehaviorRating = donorBehaviorRating;
    }
    
    public Integer getHospitalRating() {
        return hospitalRating;
    }
    
    public void setHospitalRating(Integer hospitalRating) {
        this.hospitalRating = hospitalRating;
    }
    
    public String getImprovementSuggestion() {
        return improvementSuggestion;
    }
    
    public void setImprovementSuggestion(String improvementSuggestion) {
        this.improvementSuggestion = improvementSuggestion;
    }
    
    public Boolean getWouldDonateAgain() {
        return wouldDonateAgain;
    }
    
    public void setWouldDonateAgain(Boolean wouldDonateAgain) {
        this.wouldDonateAgain = wouldDonateAgain;
    }
    
    public Boolean getWouldRecommend() {
        return wouldRecommend;
    }
    
    public void setWouldRecommend(Boolean wouldRecommend) {
        this.wouldRecommend = wouldRecommend;
    }
    
    public String getRequestId() {
        return requestId;
    }
    
    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }
    
    public String getRecipientName() {
        return recipientName;
    }
    
    public void setRecipientName(String recipientName) {
        this.recipientName = recipientName;
    }
    
    public Boolean getIsAnonymous() {
        return isAnonymous;
    }
    
    public void setIsAnonymous(Boolean isAnonymous) {
        this.isAnonymous = isAnonymous;
    }
    
    public Boolean getIsApproved() {
        return isApproved;
    }
    
    public void setIsApproved(Boolean isApproved) {
        this.isApproved = isApproved;
        if (isApproved && this.approvedAt == null) {
            this.approvedAt = LocalDateTime.now();
        }
    }
    
    public Boolean getIsPublished() {
        return isPublished;
    }
    
    public void setIsPublished(Boolean isPublished) {
        this.isPublished = isPublished;
    }
    
    public String getSentiment() {
        return sentiment;
    }
    
    public void setSentiment(String sentiment) {
        this.sentiment = sentiment;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getApprovedAt() {
        return approvedAt;
    }
    
    public void setApprovedAt(LocalDateTime approvedAt) {
        this.approvedAt = approvedAt;
    }
}

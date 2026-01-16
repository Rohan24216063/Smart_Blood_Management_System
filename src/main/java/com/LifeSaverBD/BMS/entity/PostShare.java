package com.LifeSaverBD.BMS.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "post_shares")
public class PostShare {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "original_post_id", nullable = false)
    private Post originalPost;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shared_by_user_id", nullable = false)
    private User sharedByUser;
    
    @Column(columnDefinition = "TEXT")
    private String shareMessage; // Optional message when sharing
    
    @Column(nullable = false)
    private LocalDateTime sharedAt;
    
    @PrePersist
    protected void onCreate() {
        sharedAt = LocalDateTime.now();
    }
    
    // Constructors
    public PostShare() {}
    
    public PostShare(Post originalPost, User sharedByUser, String shareMessage) {
        this.originalPost = originalPost;
        this.sharedByUser = sharedByUser;
        this.shareMessage = shareMessage;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public Post getOriginalPost() {
        return originalPost;
    }
    
    public void setOriginalPost(Post originalPost) {
        this.originalPost = originalPost;
    }
    
    public User getSharedByUser() {
        return sharedByUser;
    }
    
    public void setSharedByUser(User sharedByUser) {
        this.sharedByUser = sharedByUser;
    }
    
    public String getShareMessage() {
        return shareMessage;
    }
    
    public void setShareMessage(String shareMessage) {
        this.shareMessage = shareMessage;
    }
    
    public LocalDateTime getSharedAt() {
        return sharedAt;
    }
    
    public void setSharedAt(LocalDateTime sharedAt) {
        this.sharedAt = sharedAt;
    }
}

package com.LifeSaverBD.BMS.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.LifeSaverBD.BMS.entity.Notification;
import com.LifeSaverBD.BMS.entity.User;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    
    // Find all notifications for a user ordered by created date (newest first)
    @Query("SELECT n FROM Notification n WHERE n.user = :user ORDER BY n.createdAt DESC")
    List<Notification> findAllByUserOrderByCreatedAtDesc(@Param("user") User user);
    
    // Find unread notifications for a user
    @Query("SELECT n FROM Notification n WHERE n.user = :user AND n.isRead = false ORDER BY n.createdAt DESC")
    List<Notification> findUnreadByUser(@Param("user") User user);
    
    // Count unread notifications for a user
    @Query("SELECT COUNT(n) FROM Notification n WHERE n.user = :user AND n.isRead = false")
    Long countUnreadByUser(@Param("user") User user);
    
    // Find notifications by type
    @Query("SELECT n FROM Notification n WHERE n.user = :user AND n.type = :type ORDER BY n.createdAt DESC")
    List<Notification> findByUserAndType(@Param("user") User user, @Param("type") String type);
    
    // Find notifications by priority
    @Query("SELECT n FROM Notification n WHERE n.user = :user AND n.priority = :priority ORDER BY n.createdAt DESC")
    List<Notification> findByUserAndPriority(@Param("user") User user, @Param("priority") String priority);
    
    // Find urgent unread notifications
    @Query("SELECT n FROM Notification n WHERE n.user = :user AND n.isRead = false AND n.priority = 'URGENT' ORDER BY n.createdAt DESC")
    List<Notification> findUrgentUnreadByUser(@Param("user") User user);
    
    // Mark notification as read
    @Modifying
    @Transactional
    @Query("UPDATE Notification n SET n.isRead = true, n.readAt = :readAt WHERE n.id = :id")
    void markAsRead(@Param("id") Long id, @Param("readAt") LocalDateTime readAt);
    
    // Mark all notifications as read for a user
    @Modifying
    @Transactional
    @Query("UPDATE Notification n SET n.isRead = true, n.readAt = :readAt WHERE n.user = :user AND n.isRead = false")
    void markAllAsReadByUser(@Param("user") User user, @Param("readAt") LocalDateTime readAt);
    
    // Delete old notifications (older than 90 days)
    @Modifying
    @Transactional
    @Query("DELETE FROM Notification n WHERE n.createdAt < :date")
    void deleteOldNotifications(@Param("date") LocalDateTime date);
    
    // Find recent notifications (last 7 days)
    @Query("SELECT n FROM Notification n WHERE n.user = :user AND n.createdAt > :date ORDER BY n.createdAt DESC")
    List<Notification> findRecentByUser(@Param("user") User user, @Param("date") LocalDateTime date);
    
    // Find AI-generated notifications
    @Query("SELECT n FROM Notification n WHERE n.user = :user AND n.isAiGenerated = true ORDER BY n.createdAt DESC")
    List<Notification> findAiGeneratedByUser(@Param("user") User user);
    
    // Search notifications by keyword
    @Query("SELECT n FROM Notification n WHERE n.user = :user AND (LOWER(n.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(n.message) LIKE LOWER(CONCAT('%', :keyword, '%'))) ORDER BY n.createdAt DESC")
    List<Notification> searchByKeyword(@Param("user") User user, @Param("keyword") String keyword);
    
    // Find notifications by date range
    @Query("SELECT n FROM Notification n WHERE n.user = :user AND n.createdAt BETWEEN :startDate AND :endDate ORDER BY n.createdAt DESC")
    List<Notification> findByDateRange(@Param("user") User user, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);
    
    // Count notifications by type
    @Query("SELECT COUNT(n) FROM Notification n WHERE n.user = :user AND n.type = :type")
    Long countByUserAndType(@Param("user") User user, @Param("type") String type);
}

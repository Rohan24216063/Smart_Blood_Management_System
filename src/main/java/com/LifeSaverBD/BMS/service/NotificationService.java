package com.LifeSaverBD.BMS.service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.LifeSaverBD.BMS.entity.BloodRequest;
import com.LifeSaverBD.BMS.entity.Notification;
import com.LifeSaverBD.BMS.entity.User;
import com.LifeSaverBD.BMS.repository.NotificationRepository;

@Service
public class NotificationService {
    
    @Autowired
    private NotificationRepository notificationRepository;
    
    // Notification type constants
    public static final String TYPE_BLOOD_REQUEST = "BLOOD_REQUEST";
    public static final String TYPE_FRIEND_ACTIVITY = "FRIEND_ACTIVITY";
    public static final String TYPE_HOSPITAL_UPDATE = "HOSPITAL_UPDATE";
    public static final String TYPE_MESSAGE = "MESSAGE";
    public static final String TYPE_AI_SUGGESTION = "AI_SUGGESTION";
    
    // Priority constants
    public static final String PRIORITY_URGENT = "URGENT";
    public static final String PRIORITY_HIGH = "HIGH";
    public static final String PRIORITY_NORMAL = "NORMAL";
    public static final String PRIORITY_LOW = "LOW";
    
    /**
     * Create a new notification
     */
    @Transactional
    public Notification createNotification(User user, String type, String title, String message, String priority) {
        Notification notification = new Notification(user, type, title, message, priority);
        return notificationRepository.save(notification);
    }
    
    /**
     * Create blood request notification
     */
    @Transactional
    public Notification createBloodRequestNotification(User user, BloodRequest request, Double distance) {
        Notification notification = new Notification();
        notification.setUser(user);
        notification.setType(TYPE_BLOOD_REQUEST);
        notification.setPriority(PRIORITY_URGENT);
        notification.setIcon("🩸");
        notification.setBloodRequestId(request.getId());
        notification.setBloodGroup(request.getBloodGroup());
        notification.setDistance(distance);
        
        String distanceText = distance != null ? String.format("%.1fkm away", distance) : "nearby";
        notification.setTitle("Urgent Blood Request - " + request.getBloodGroup());
        notification.setMessage(request.getBloodGroup() + " blood needed urgently " + distanceText);
        notification.setActionUrl("/user/blood-requests");
        
        return notificationRepository.save(notification);
    }
    
    /**
     * Create friend activity notification
     */
    @Transactional
    public Notification createFriendActivityNotification(User user, User friend, String activityType, String details) {
        Notification notification = new Notification();
        notification.setUser(user);
        notification.setType(TYPE_FRIEND_ACTIVITY);
        notification.setPriority(PRIORITY_NORMAL);
        notification.setIcon("👥");
        notification.setFriendId(friend.getId());
        
        switch (activityType) {
            case "FRIEND_REQUEST":
                notification.setTitle("New Friend Request");
                notification.setMessage("You have a new friend request from " + friend.getName());
                notification.setActionUrl("/user/friends");
                break;
            case "FRIEND_ACCEPTED":
                notification.setTitle("Friend Request Accepted");
                notification.setMessage(friend.getName() + " accepted your friend request");
                notification.setActionUrl("/user/friends");
                break;
            case "DONATED_BLOOD":
                notification.setTitle("Friend Donated Blood");
                notification.setMessage(friend.getName() + " just donated blood! " + details);
                notification.setActionUrl("/user/newsfeed");
                break;
            case "NEW_POST":
                notification.setTitle("New Post");
                notification.setMessage(friend.getName() + " shared a new post");
                notification.setActionUrl("/user/newsfeed");
                break;
        }
        
        return notificationRepository.save(notification);
    }
    
    /**
     * Create hospital/organization notification
     */
    @Transactional
    public Notification createHospitalNotification(User user, String hospitalName, String updateType, String details) {
        Notification notification = new Notification();
        notification.setUser(user);
        notification.setType(TYPE_HOSPITAL_UPDATE);
        notification.setPriority(PRIORITY_HIGH);
        notification.setIcon("🏥");
        
        switch (updateType) {
            case "REQUEST_APPROVED":
                notification.setTitle("Request Approved");
                notification.setMessage(hospitalName + " approved your blood request");
                notification.setActionUrl("/user/blood-requests");
                break;
            case "CAMPAIGN":
                notification.setTitle("New Blood Donation Campaign");
                notification.setMessage(hospitalName + ": " + details);
                notification.setActionUrl("/user/find-blood");
                break;
            case "EVENT":
                notification.setTitle("Upcoming Event");
                notification.setMessage(hospitalName + " - " + details);
                notification.setActionUrl("/user/dashboard");
                break;
        }
        
        return notificationRepository.save(notification);
    }
    
    /**
     * Create message notification
     */
    @Transactional
    public Notification createMessageNotification(User user, User sender, Long messageId) {
        Notification notification = new Notification();
        notification.setUser(user);
        notification.setType(TYPE_MESSAGE);
        notification.setPriority(PRIORITY_NORMAL);
        notification.setIcon("💬");
        notification.setMessageId(messageId);
        notification.setTitle("New Message");
        notification.setMessage("You have a new message from " + sender.getName());
        notification.setActionUrl("/user/messenger");
        
        return notificationRepository.save(notification);
    }
    
    /**
     * Create AI suggestion notification
     */
    @Transactional
    public Notification createAiSuggestion(User user, String suggestionType, String message) {
        Notification notification = new Notification();
        notification.setUser(user);
        notification.setType(TYPE_AI_SUGGESTION);
        notification.setPriority(PRIORITY_LOW);
        notification.setIcon("🧠");
        notification.setIsAiGenerated(true);
        
        switch (suggestionType) {
            case "DONATION_REMINDER":
                notification.setTitle("Donation Reminder");
                notification.setMessage(message);
                notification.setActionUrl("/user/donor-registration");
                break;
            case "HEALTH_TIP":
                notification.setTitle("Health Tip");
                notification.setMessage(message);
                notification.setActionUrl("/user/dashboard");
                break;
            case "ELIGIBILITY":
                notification.setTitle("Donation Eligibility");
                notification.setMessage(message);
                notification.setActionUrl("/user/donation-history");
                break;
        }
        
        return notificationRepository.save(notification);
    }
    
    /**
     * Get all notifications for a user
     */
    public List<Map<String, Object>> getAllNotifications(User user) {
        List<Notification> notifications = notificationRepository.findAllByUserOrderByCreatedAtDesc(user);
        return formatNotifications(notifications);
    }
    
    /**
     * Get unread notifications
     */
    public List<Map<String, Object>> getUnreadNotifications(User user) {
        List<Notification> notifications = notificationRepository.findUnreadByUser(user);
        return formatNotifications(notifications);
    }
    
    /**
     * Get notifications by type
     */
    public List<Map<String, Object>> getNotificationsByType(User user, String type) {
        List<Notification> notifications = notificationRepository.findByUserAndType(user, type);
        return formatNotifications(notifications);
    }
    
    /**
     * Get unread count
     */
    public Long getUnreadCount(User user) {
        return notificationRepository.countUnreadByUser(user);
    }
    
    /**
     * Mark notification as read
     */
    @Transactional
    public void markAsRead(Long notificationId) {
        notificationRepository.markAsRead(notificationId, LocalDateTime.now());
    }
    
    /**
     * Mark all notifications as read
     */
    @Transactional
    public void markAllAsRead(User user) {
        notificationRepository.markAllAsReadByUser(user, LocalDateTime.now());
    }
    
    /**
     * Search notifications
     */
    public List<Map<String, Object>> searchNotifications(User user, String keyword) {
        List<Notification> notifications = notificationRepository.searchByKeyword(user, keyword);
        return formatNotifications(notifications);
    }
    
    /**
     * Get notification statistics
     */
    public Map<String, Object> getNotificationStats(User user) {
        Map<String, Object> stats = new HashMap<>();
        
        stats.put("totalUnread", notificationRepository.countUnreadByUser(user));
        stats.put("bloodRequests", notificationRepository.countByUserAndType(user, TYPE_BLOOD_REQUEST));
        stats.put("friendActivity", notificationRepository.countByUserAndType(user, TYPE_FRIEND_ACTIVITY));
        stats.put("hospitalUpdates", notificationRepository.countByUserAndType(user, TYPE_HOSPITAL_UPDATE));
        stats.put("messages", notificationRepository.countByUserAndType(user, TYPE_MESSAGE));
        stats.put("aiSuggestions", notificationRepository.countByUserAndType(user, TYPE_AI_SUGGESTION));
        
        return stats;
    }
    
    /**
     * Format notifications for display
     */
    private List<Map<String, Object>> formatNotifications(List<Notification> notifications) {
        List<Map<String, Object>> formattedList = new ArrayList<>();
        
        for (Notification notification : notifications) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", notification.getId());
            map.put("type", notification.getType());
            map.put("title", notification.getTitle());
            map.put("message", notification.getMessage());
            map.put("priority", notification.getPriority());
            map.put("isRead", notification.getIsRead());
            map.put("icon", notification.getIcon());
            map.put("actionUrl", notification.getActionUrl());
            map.put("bloodGroup", notification.getBloodGroup());
            map.put("distance", notification.getDistance());
            map.put("isAiGenerated", notification.getIsAiGenerated());
            map.put("timeAgo", formatTimeAgo(notification.getCreatedAt()));
            map.put("createdAt", notification.getCreatedAt());
            
            formattedList.add(map);
        }
        
        return formattedList;
    }
    
    /**
     * Format time ago
     */
    private String formatTimeAgo(LocalDateTime dateTime) {
        if (dateTime == null) return "";
        
        Duration duration = Duration.between(dateTime, LocalDateTime.now());
        long seconds = duration.getSeconds();
        
        if (seconds < 60) {
            return "Just now";
        } else if (seconds < 3600) {
            long minutes = seconds / 60;
            return minutes + "m ago";
        } else if (seconds < 86400) {
            long hours = seconds / 3600;
            return hours + "h ago";
        } else if (seconds < 604800) {
            long days = seconds / 86400;
            return days + "d ago";
        } else {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM dd");
            return dateTime.format(formatter);
        }
    }
    
    /**
     * Clean up old notifications (scheduled task)
     */
    @Transactional
    public void cleanupOldNotifications() {
        LocalDateTime ninetyDaysAgo = LocalDateTime.now().minusDays(90);
        notificationRepository.deleteOldNotifications(ninetyDaysAgo);
    }
    
    /**
     * Create simple notification - overloaded method for post interactions
     */
    @Transactional
    public Notification createNotification(Long userId, String type, String message, String actionUrl) {
        Notification notification = new Notification();
        
        // Create a User object with just the ID - we don't need to fetch the full user
        User user = new User();
        user.setId(userId);
        
        notification.setUser(user);
        notification.setType(type);
        notification.setTitle(message);
        notification.setMessage(message);
        notification.setPriority(PRIORITY_NORMAL);
        notification.setActionUrl(actionUrl);
        notification.setIcon("🔔");
        
        return notificationRepository.save(notification);
    }
}

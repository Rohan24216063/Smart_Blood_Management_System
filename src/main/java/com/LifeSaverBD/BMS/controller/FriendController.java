package com.LifeSaverBD.BMS.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.LifeSaverBD.BMS.dto.UserSearchDTO;
import com.LifeSaverBD.BMS.entity.User;
import com.LifeSaverBD.BMS.service.FriendService;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/friends")
public class FriendController {
    
    @Autowired
    private FriendService friendService;
    
    // Send friend request
    @PostMapping("/request/{friendId}")
    public ResponseEntity<Map<String, Object>> sendFriendRequest(
            @PathVariable Long friendId,
            HttpSession session) {
        
        Long userId = (Long) session.getAttribute("userId");
        Map<String, Object> response = new HashMap<>();
        
        if (userId == null) {
            response.put("success", false);
            response.put("message", "User not logged in");
            return ResponseEntity.status(401).body(response);
        }
        
        boolean success = friendService.sendFriendRequest(userId, friendId);
        
        response.put("success", success);
        response.put("message", success ? "Friend request sent!" : "Failed to send friend request");
        
        return ResponseEntity.ok(response);
    }
    
    // Accept friend request
    @PostMapping("/accept/{requesterId}")
    public ResponseEntity<Map<String, Object>> acceptFriendRequest(
            @PathVariable Long requesterId,
            HttpSession session) {
        
        Long userId = (Long) session.getAttribute("userId");
        Map<String, Object> response = new HashMap<>();
        
        if (userId == null) {
            response.put("success", false);
            response.put("message", "User not logged in");
            return ResponseEntity.status(401).body(response);
        }
        
        boolean success = friendService.acceptFriendRequest(userId, requesterId);
        
        response.put("success", success);
        response.put("message", success ? "Friend request accepted!" : "Failed to accept request");
        
        return ResponseEntity.ok(response);
    }
    
    // Decline friend request
    @PostMapping("/decline/{requesterId}")
    public ResponseEntity<Map<String, Object>> declineFriendRequest(
            @PathVariable Long requesterId,
            HttpSession session) {
        
        Long userId = (Long) session.getAttribute("userId");
        Map<String, Object> response = new HashMap<>();
        
        if (userId == null) {
            response.put("success", false);
            response.put("message", "User not logged in");
            return ResponseEntity.status(401).body(response);
        }
        
        boolean success = friendService.declineFriendRequest(userId, requesterId);
        
        response.put("success", success);
        response.put("message", success ? "Friend request declined" : "Failed to decline request");
        
        return ResponseEntity.ok(response);
    }
    
    // Cancel outgoing friend request
    @PostMapping("/cancel/{friendId}")
    public ResponseEntity<Map<String, Object>> cancelFriendRequest(
            @PathVariable Long friendId,
            HttpSession session) {
        
        Long userId = (Long) session.getAttribute("userId");
        Map<String, Object> response = new HashMap<>();
        
        if (userId == null) {
            response.put("success", false);
            response.put("message", "User not logged in");
            return ResponseEntity.status(401).body(response);
        }
        
        boolean success = friendService.cancelFriendRequest(userId, friendId);
        
        response.put("success", success);
        response.put("message", success ? "Friend request cancelled" : "Failed to cancel request");
        
        return ResponseEntity.ok(response);
    }
    
    // Remove friend
    @PostMapping("/remove/{friendId}")
    public ResponseEntity<Map<String, Object>> removeFriend(
            @PathVariable Long friendId,
            HttpSession session) {
        
        Long userId = (Long) session.getAttribute("userId");
        Map<String, Object> response = new HashMap<>();
        
        if (userId == null) {
            response.put("success", false);
            response.put("message", "User not logged in");
            return ResponseEntity.status(401).body(response);
        }
        
        boolean success = friendService.removeFriend(userId, friendId);
        
        response.put("success", success);
        response.put("message", success ? "Friend removed" : "Failed to remove friend");
        
        return ResponseEntity.ok(response);
    }
    
    // Get friendship status
    @GetMapping("/status/{friendId}")
    public ResponseEntity<Map<String, Object>> getFriendshipStatus(
            @PathVariable Long friendId,
            HttpSession session) {
        
        Long userId = (Long) session.getAttribute("userId");
        Map<String, Object> response = new HashMap<>();
        
        if (userId == null) {
            response.put("success", false);
            response.put("message", "User not logged in");
            return ResponseEntity.status(401).body(response);
        }
        
        String status = friendService.getFriendshipStatus(userId, friendId);
        Long mutualFriends = friendService.getMutualFriendsCount(userId, friendId);
        
        response.put("success", true);
        response.put("status", status);
        response.put("mutualFriends", mutualFriends);
        
        // Add boolean flags for frontend
        response.put("isFriend", "FRIENDS".equals(status));
        response.put("requestSent", "REQUEST_SENT".equals(status));
        response.put("requestReceived", "REQUEST_RECEIVED".equals(status));
        
        return ResponseEntity.ok(response);
    }
    
    // Search users
    @GetMapping("/search")
    public ResponseEntity<List<UserSearchDTO>> searchUsers(
            @RequestParam String query,
            HttpSession session) {
        
        Long userId = (Long) session.getAttribute("userId");
        
        if (userId == null) {
            return ResponseEntity.status(401).build();
        }
        
        List<User> users = friendService.searchUsers(userId, query, 50);
        // Map to safe DTOs to avoid exposing sensitive fields like password
        List<UserSearchDTO> results = users.stream().map(u -> new UserSearchDTO(
                u.getId(),
                u.getName(),
                u.getEmail(),
                u.getBloodGroup(),
                u.getAddress(),
                u.getProfilePhotoUrl(),
                u.getCoverPhotoUrl()
        )).toList();
        return ResponseEntity.ok(results);
    }
}

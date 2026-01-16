package com.LifeSaverBD.BMS.service;

import com.LifeSaverBD.BMS.entity.Friendship;
import com.LifeSaverBD.BMS.entity.FriendshipStatus;
import com.LifeSaverBD.BMS.entity.User;
import com.LifeSaverBD.BMS.repository.FriendshipRepository;
import com.LifeSaverBD.BMS.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class FriendService {
    
    @Autowired
    private FriendshipRepository friendshipRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    // Send friend request
    @Transactional
    public boolean sendFriendRequest(Long userId, Long friendId) {
        if (userId.equals(friendId)) {
            return false; // Cannot send request to self
        }
        
        // Check if friendship already exists
        if (friendshipRepository.existsFriendship(userId, friendId)) {
            return false;
        }
        
        User user = userRepository.findById(userId).orElse(null);
        User friend = userRepository.findById(friendId).orElse(null);
        
        if (user == null || friend == null) {
            return false;
        }
        
        Friendship friendship = new Friendship();
        friendship.setUser(user);
        friendship.setFriend(friend);
        friendship.setStatus(FriendshipStatus.PENDING);
        
        friendshipRepository.save(friendship);
        return true;
    }
    
    // Accept friend request
    @Transactional
    public boolean acceptFriendRequest(Long userId, Long requesterId) {
        Optional<Friendship> friendshipOpt = friendshipRepository.findFriendshipBetween(userId, requesterId);
        
        if (friendshipOpt.isEmpty()) {
            return false;
        }
        
        Friendship friendship = friendshipOpt.get();
        
        // Check if user is the receiver of the request
        if (!friendship.getFriend().getId().equals(userId)) {
            return false;
        }
        
        if (friendship.getStatus() != FriendshipStatus.PENDING) {
            return false;
        }
        
        friendship.setStatus(FriendshipStatus.ACCEPTED);
        friendshipRepository.save(friendship);
        return true;
    }
    
    // Decline friend request
    @Transactional
    public boolean declineFriendRequest(Long userId, Long requesterId) {
        Optional<Friendship> friendshipOpt = friendshipRepository.findFriendshipBetween(userId, requesterId);
        
        if (friendshipOpt.isEmpty()) {
            return false;
        }
        
        Friendship friendship = friendshipOpt.get();
        
        // Check if user is the receiver of the request
        if (!friendship.getFriend().getId().equals(userId)) {
            return false;
        }
        
        friendshipRepository.delete(friendship);
        return true;
    }
    
    // Cancel outgoing friend request
    @Transactional
    public boolean cancelFriendRequest(Long userId, Long friendId) {
        Optional<Friendship> friendshipOpt = friendshipRepository.findFriendshipBetween(userId, friendId);
        
        if (friendshipOpt.isEmpty()) {
            return false;
        }
        
        Friendship friendship = friendshipOpt.get();
        
        // Check if user is the sender
        if (!friendship.getUser().getId().equals(userId)) {
            return false;
        }
        
        if (friendship.getStatus() != FriendshipStatus.PENDING) {
            return false;
        }
        
        friendshipRepository.delete(friendship);
        return true;
    }
    
    // Remove friend
    @Transactional
    public boolean removeFriend(Long userId, Long friendId) {
        Optional<Friendship> friendshipOpt = friendshipRepository.findFriendshipBetween(userId, friendId);
        
        if (friendshipOpt.isEmpty()) {
            return false;
        }
        
        Friendship friendship = friendshipOpt.get();
        
        if (friendship.getStatus() != FriendshipStatus.ACCEPTED) {
            return false;
        }
        
        friendshipRepository.delete(friendship);
        return true;
    }
    
    // Get all friends
    public List<User> getFriends(Long userId) {
        // Get all friendships and extract the friend User
        List<Friendship> friendships = friendshipRepository.findAllByUserIdAndStatus(userId, FriendshipStatus.ACCEPTED);
        return friendships.stream()
                .map(f -> f.getUser().getId().equals(userId) ? f.getFriend() : f.getUser())
                .collect(Collectors.toList());
    }
    
    // Get friends count
    public Long getFriendsCount(Long userId) {
        return friendshipRepository.countByUserIdAndStatus(userId, FriendshipStatus.ACCEPTED);
    }
    
    // Get incoming friend requests
    public List<Friendship> getIncomingRequests(Long userId) {
        return friendshipRepository.findByFriendIdAndStatus(userId, FriendshipStatus.PENDING);
    }
    
    // Get outgoing friend requests
    public List<Friendship> getOutgoingRequests(Long userId) {
        return friendshipRepository.findByUserIdAndStatus(userId, FriendshipStatus.PENDING);
    }
    
    // Get mutual friends count
    public Long getMutualFriendsCount(Long userId1, Long userId2) {
        List<User> user1Friends = getFriends(userId1);
        List<User> user2Friends = getFriends(userId2);
        
        Set<Long> user1FriendIds = user1Friends.stream().map(User::getId).collect(Collectors.toSet());
        return user2Friends.stream().filter(u -> user1FriendIds.contains(u.getId())).count();
    }
    
    // Check friendship status
    public String getFriendshipStatus(Long userId, Long friendId) {
        Optional<Friendship> friendshipOpt = friendshipRepository.findFriendshipBetween(userId, friendId);
        
        if (friendshipOpt.isEmpty()) {
            return "NONE";
        }
        
        Friendship friendship = friendshipOpt.get();
        
        if (friendship.getStatus() == FriendshipStatus.ACCEPTED) {
            return "FRIENDS";
        } else if (friendship.getStatus() == FriendshipStatus.PENDING) {
            if (friendship.getUser().getId().equals(userId)) {
                return "REQUEST_SENT";
            } else {
                return "REQUEST_RECEIVED";
            }
        }
        
        return "NONE";
    }
    
    // Get friend suggestions (users not already friends, ordered by mutual friends and proximity)
    public List<User> getFriendSuggestions(Long userId, int limit) {
        User currentUser = userRepository.findById(userId).orElse(null);
        if (currentUser == null) {
            return new ArrayList<>();
        }
        
        // Get all users except current user
        List<User> allUsers = userRepository.findAll().stream()
                .filter(u -> !u.getId().equals(userId))
                .collect(Collectors.toList());
        
        // Get current friends and pending requests
        Set<Long> friendIds = new HashSet<>();
        List<Friendship> acceptedFriendships = friendshipRepository.findAllByUserIdAndStatus(userId, FriendshipStatus.ACCEPTED);
        acceptedFriendships.forEach(f -> {
            friendIds.add(f.getUser().getId().equals(userId) ? f.getFriend().getId() : f.getUser().getId());
        });
        friendshipRepository.findByFriendIdAndStatus(userId, FriendshipStatus.PENDING).forEach(f -> friendIds.add(f.getUser().getId()));
        friendshipRepository.findByUserIdAndStatus(userId, FriendshipStatus.PENDING).forEach(f -> friendIds.add(f.getFriend().getId()));
        
        // Filter out friends and pending requests
        List<User> suggestions = allUsers.stream()
                .filter(u -> !friendIds.contains(u.getId()))
                .collect(Collectors.toList());
        
        // Sort by blood group match, then by mutual friends (simplified)
        suggestions.sort((u1, u2) -> {
            int score1 = 0;
            int score2 = 0;
            
            // Same blood group gets priority
            if (u1.getBloodGroup() != null && u1.getBloodGroup().equals(currentUser.getBloodGroup())) {
                score1 += 10;
            }
            if (u2.getBloodGroup() != null && u2.getBloodGroup().equals(currentUser.getBloodGroup())) {
                score2 += 10;
            }
            
            return Integer.compare(score2, score1); // Descending order
        });
        
        return suggestions.stream().limit(limit).collect(Collectors.toList());
    }
    
    // Search users by name, blood group, or location
    public List<User> searchUsers(Long currentUserId, String searchTerm, int limit) {
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return new ArrayList<>();
        }
        
        String term = searchTerm.toLowerCase();
        
        return userRepository.findAll().stream()
                .filter(u -> !u.getId().equals(currentUserId)) // Exclude current user
                .filter(u -> {
                    // Search in name
                    if (u.getName() != null && u.getName().toLowerCase().contains(term)) {
                        return true;
                    }
                    // Search in email
                    if (u.getEmail() != null && u.getEmail().toLowerCase().contains(term)) {
                        return true;
                    }
                    // Search in blood group
                    if (u.getBloodGroup() != null && u.getBloodGroup().toLowerCase().contains(term)) {
                        return true;
                    }
                    // Search in address/location
                    if (u.getAddress() != null && u.getAddress().toLowerCase().contains(term)) {
                        return true;
                    }
                    return false;
                })
                .limit(limit)
                .collect(Collectors.toList());
    }
}

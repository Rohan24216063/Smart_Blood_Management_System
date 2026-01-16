package com.LifeSaverBD.BMS.controller;

import com.LifeSaverBD.BMS.entity.User;
import com.LifeSaverBD.BMS.repository.*;
import com.LifeSaverBD.BMS.service.FriendService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ProfileApiController {

    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private DonationRepository donationRepository;
    
    @Autowired
    private FriendService friendService;
    
    @Autowired
    private BloodRequestRepository bloodRequestRepository;
    
    @Autowired
    private AchievementRepository achievementRepository;
    
    @Autowired
    private com.LifeSaverBD.BMS.service.PostService postService;
    
    @Autowired
    private com.LifeSaverBD.BMS.repository.PostReactionRepository postReactionRepository;
    
    @Autowired
    private com.LifeSaverBD.BMS.repository.CommentRepository commentRepository;

    @GetMapping("/profile/data")
    public ResponseEntity<Map<String, Object>> getProfileData(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        
        if (userId == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Not logged in"));
        }
        
        return getProfileDataForUser(userId, userId);
    }
    
    @GetMapping("/profile/data/{userId}")
    public ResponseEntity<Map<String, Object>> getProfileDataById(
            @PathVariable Long userId,
            HttpSession session) {
        
        Long loggedInUserId = (Long) session.getAttribute("userId");
        
        if (loggedInUserId == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Not logged in"));
        }
        
        return getProfileDataForUser(userId, loggedInUserId);
    }
    
    private ResponseEntity<Map<String, Object>> getProfileDataForUser(Long userId, Long loggedInUserId) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return ResponseEntity.status(404).body(Map.of("error", "User not found"));
        }
        
        // Prepare response
        Map<String, Object> response = new HashMap<>();
        
        // Check if viewing own profile
        boolean isOwnProfile = userId.equals(loggedInUserId);
        response.put("isOwnProfile", isOwnProfile);
        
        // User basic info
        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", user.getId());
        userInfo.put("name", user.getName());
        userInfo.put("email", user.getEmail());
        userInfo.put("bloodGroup", user.getBloodGroup());
        userInfo.put("district", user.getAddress()); // Using address as district
        userInfo.put("phone", user.getPhone());
        userInfo.put("age", calculateAge(user.getDateOfBirth())); // Calculate from DOB
        userInfo.put("gender", user.getGender());
        userInfo.put("dateOfBirth", user.getDateOfBirth());
        userInfo.put("profilePhotoUrl", user.getProfilePhotoUrl());
        userInfo.put("coverPhotoUrl", user.getCoverPhotoUrl());
        
        // Get last donation date
        java.util.List<com.LifeSaverBD.BMS.entity.Donation> recentDonations = 
            donationRepository.findTop1ByDonorOrderByDonationDateDesc(user);
        if (!recentDonations.isEmpty()) {
            userInfo.put("lastDonationDate", recentDonations.get(0).getDonationDate().toString());
        } else {
            userInfo.put("lastDonationDate", null);
        }
        
        // Stats
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalDonations", donationRepository.countByDonor(user));
        stats.put("totalFriends", friendService.getFriendsCount(userId));
        stats.put("achievementCount", achievementRepository.countByUser(user));
        
        Integer totalUnits = donationRepository.getTotalUnitsDonatedByDonor(user);
        stats.put("livesSaved", (totalUnits != null ? totalUnits : 0) * 3);
        
        response.put("user", userInfo);
        response.put("stats", stats);
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/profile/friends")
    public ResponseEntity<?> getProfileFriends(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        
        if (userId == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Not logged in"));
        }
        
        return getProfileFriendsForUser(userId);
    }
    
    @GetMapping("/profile/friends/{userId}")
    public ResponseEntity<?> getProfileFriendsById(
            @PathVariable Long userId,
            HttpSession session) {
        
        Long loggedInUserId = (Long) session.getAttribute("userId");
        
        if (loggedInUserId == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Not logged in"));
        }
        
        return getProfileFriendsForUser(userId);
    }
    
    private ResponseEntity<?> getProfileFriendsForUser(Long userId) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return ResponseEntity.status(404).body(Map.of("error", "User not found"));
        }
        
        // Get friends list
        java.util.List<User> friends = friendService.getFriends(userId);
        
        // Map friends to simple objects
        java.util.List<Map<String, Object>> friendsList = friends.stream()
            .map(friend -> {
                Map<String, Object> friendData = new HashMap<>();
                friendData.put("id", friend.getId());
                friendData.put("name", friend.getName());
                friendData.put("bloodGroup", friend.getBloodGroup());
                friendData.put("address", friend.getAddress());
                friendData.put("profilePhotoUrl", friend.getProfilePhotoUrl());
                return friendData;
            })
            .collect(java.util.stream.Collectors.toList());
        
        return ResponseEntity.ok(Map.of(
            "friends", friendsList,
            "count", friendsList.size()
        ));
    }
    
    @GetMapping("/profile/posts")
    public ResponseEntity<?> getProfilePosts(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        
        if (userId == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Not logged in"));
        }
        
        return getProfilePostsForUser(userId, userId); // Same user viewing own profile
    }
    
    @GetMapping("/profile/posts/{userId}")
    public ResponseEntity<?> getProfilePostsById(
            @PathVariable Long userId,
            HttpSession session) {
        
        Long loggedInUserId = (Long) session.getAttribute("userId");
        
        if (loggedInUserId == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Not logged in"));
        }
        
        return getProfilePostsForUser(userId, loggedInUserId);
    }
    
    private ResponseEntity<?> getProfilePostsForUser(Long userId, Long loggedInUserId) {
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return ResponseEntity.status(404).body(Map.of("error", "User not found"));
        }
        
        // Check if viewing own profile
        boolean isOwnProfile = (loggedInUserId != null && loggedInUserId.equals(userId));
        
        // Get user's posts
        java.util.List<com.LifeSaverBD.BMS.entity.Post> posts = postService.getPostsByUser(userId);
        
        // Map posts to simple objects
        java.util.List<Map<String, Object>> postsList = posts.stream()
            .map(post -> {
                Map<String, Object> postData = new HashMap<>();
                postData.put("id", post.getId());
                postData.put("content", post.getContent());
                postData.put("createdAt", post.getCreatedAt() != null ? post.getCreatedAt().toString() : "");
                postData.put("authorName", post.getUser().getName());
                postData.put("authorId", post.getUser().getId());
                postData.put("authorPhotoUrl", post.getUser().getProfilePhotoUrl()); // Add author photo
                
                // Add media URLs
                postData.put("imageUrls", post.getImageUrls());
                postData.put("videoUrl", post.getVideoUrl());
                
                // Add reactions count
                Long reactionsCount = postReactionRepository.countByPost(post);
                postData.put("likes", reactionsCount != null ? reactionsCount : 0);
                
                // Add comments count
                Long commentsCount = commentRepository.countByPost(post);
                postData.put("comments", commentsCount != null ? commentsCount : 0);
                
                // Add shares count (TODO: implement shares table)
                postData.put("shares", 0);
                
                return postData;
            })
            .collect(java.util.stream.Collectors.toList());
        
        return ResponseEntity.ok(Map.of(
            "posts", postsList,
            "count", postsList.size(),
            "isOwnProfile", isOwnProfile
        ));
    }
    
    private Integer calculateAge(String dateOfBirth) {
        if (dateOfBirth == null || dateOfBirth.isEmpty()) {
            return null;
        }
        try {
            // Assuming format is YYYY-MM-DD or similar
            String[] parts = dateOfBirth.split("-");
            if (parts.length >= 1) {
                int birthYear = Integer.parseInt(parts[0]);
                int currentYear = java.time.Year.now().getValue();
                return currentYear - birthYear;
            }
        } catch (Exception e) {
            // Return null if parsing fails
        }
        return null;
    }
    
    @PutMapping("/profile/data")
    public ResponseEntity<Map<String, Object>> updateProfile(
            @RequestBody Map<String, String> updates,
            HttpSession session) {
        
        Long userId = (Long) session.getAttribute("userId");
        
        if (userId == null) {
            return ResponseEntity.status(401)
                .body(Map.of("success", false, "message", "Not logged in"));
        }
        
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return ResponseEntity.status(404)
                .body(Map.of("success", false, "message", "User not found"));
        }
        
        try {
            // Update user fields
            if (updates.containsKey("name")) {
                user.setName(updates.get("name"));
            }
            if (updates.containsKey("email")) {
                user.setEmail(updates.get("email"));
            }
            if (updates.containsKey("phone")) {
                user.setPhone(updates.get("phone"));
            }
            if (updates.containsKey("bloodGroup")) {
                user.setBloodGroup(updates.get("bloodGroup"));
            }
            if (updates.containsKey("gender")) {
                user.setGender(updates.get("gender"));
            }
            if (updates.containsKey("address")) {
                user.setAddress(updates.get("address"));
            }
            if (updates.containsKey("dateOfBirth")) {
                user.setDateOfBirth(updates.get("dateOfBirth"));
            }
            
            userRepository.save(user);
            
            return ResponseEntity.ok(Map.of("success", true, "message", "Profile updated successfully"));
            
        } catch (Exception e) {
            return ResponseEntity.status(500)
                .body(Map.of("success", false, "message", "Error updating profile: " + e.getMessage()));
        }
    }
    
    // Upload Profile Photo
    @PostMapping("/profile/upload-photo")
    public ResponseEntity<Map<String, Object>> uploadProfilePhoto(
            @RequestParam("profilePhoto") org.springframework.web.multipart.MultipartFile file,
            HttpSession session) {
        
        System.out.println("===== Profile Photo Upload Request Received =====");
        
        Long userId = (Long) session.getAttribute("userId");
        System.out.println("User ID from session: " + userId);
        
        if (userId == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Not authenticated"));
        }
        
        try {
            System.out.println("File name: " + file.getOriginalFilename());
            System.out.println("File size: " + file.getSize() + " bytes");
            System.out.println("Content type: " + file.getContentType());
            
            // Validate file
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "No file selected"));
            }
            
            // Check file size (max 5MB)
            if (file.getSize() > 5 * 1024 * 1024) {
                return ResponseEntity.badRequest().body(Map.of("error", "File size should be less than 5MB"));
            }
            
            // Check file type
            String contentType = file.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                return ResponseEntity.badRequest().body(Map.of("error", "Only image files are allowed"));
            }
            
            // Save to both src and target folders for immediate access
            String projectDir = System.getProperty("user.dir");
            String srcUploadsDir = projectDir + "/src/main/resources/static/uploads/profiles/";
            String targetUploadsDir = projectDir + "/target/classes/static/uploads/profiles/";
            
            // Create directories if they don't exist
            java.io.File srcUploadDir = new java.io.File(srcUploadsDir);
            java.io.File targetUploadDir = new java.io.File(targetUploadsDir);
            
            if (!srcUploadDir.exists()) {
                srcUploadDir.mkdirs();
            }
            if (!targetUploadDir.exists()) {
                targetUploadDir.mkdirs();
            }
            
            // Generate unique filename
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename != null ? originalFilename.substring(originalFilename.lastIndexOf(".")) : ".jpg";
            String filename = "profile_" + userId + "_" + System.currentTimeMillis() + extension;
            
            System.out.println("Generated filename: " + filename);
            System.out.println("Source dir: " + srcUploadsDir);
            System.out.println("Target dir: " + targetUploadsDir);
            
            // Save to both locations
            file.transferTo(new java.io.File(srcUploadsDir + filename));
            System.out.println("File saved to source directory");
            
            // Copy file content for second save
            java.nio.file.Files.copy(
                new java.io.File(srcUploadsDir + filename).toPath(),
                new java.io.File(targetUploadsDir + filename).toPath(),
                java.nio.file.StandardCopyOption.REPLACE_EXISTING
            );
            System.out.println("File copied to target directory");
            
            // Update user's photo URL in database
            User user = userRepository.findById(userId).orElse(null);
            if (user != null) {
                String photoUrl = "/uploads/profiles/" + filename;
                user.setProfilePhotoUrl(photoUrl);
                userRepository.save(user);
                
                System.out.println("Photo URL saved to database: " + photoUrl);
                System.out.println("===== Upload Successful =====");
                
                return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Profile photo uploaded successfully",
                    "photoUrl", photoUrl
                ));
            } else {
                return ResponseEntity.status(404).body(Map.of("error", "User not found"));
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("error", "Error uploading photo: " + e.getMessage()));
        }
    }
    
    // Upload Cover Photo
    @PostMapping("/profile/upload-cover")
    public ResponseEntity<Map<String, Object>> uploadCoverPhoto(
            @RequestParam("coverPhoto") org.springframework.web.multipart.MultipartFile file,
            HttpSession session) {
        
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Not authenticated"));
        }
        
        try {
            // Validate file
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "No file selected"));
            }
            
            // Check file size (max 10MB)
            if (file.getSize() > 10 * 1024 * 1024) {
                return ResponseEntity.badRequest().body(Map.of("error", "File size should be less than 10MB"));
            }
            
            // Check file type
            String contentType = file.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                return ResponseEntity.badRequest().body(Map.of("error", "Only image files are allowed"));
            }
            
            // Save to both src and target folders
            String projectDir = System.getProperty("user.dir");
            String srcUploadsDir = projectDir + "/src/main/resources/static/uploads/covers/";
            String targetUploadsDir = projectDir + "/target/classes/static/uploads/covers/";
            
            // Create directories
            java.io.File srcUploadDir = new java.io.File(srcUploadsDir);
            java.io.File targetUploadDir = new java.io.File(targetUploadsDir);
            
            if (!srcUploadDir.exists()) {
                srcUploadDir.mkdirs();
            }
            if (!targetUploadDir.exists()) {
                targetUploadDir.mkdirs();
            }
            
            // Generate unique filename
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename != null ? originalFilename.substring(originalFilename.lastIndexOf(".")) : ".jpg";
            String filename = "cover_" + userId + "_" + System.currentTimeMillis() + extension;
            
            // Save to source directory first
            file.transferTo(new java.io.File(srcUploadsDir + filename));
            
            // Copy to target directory for immediate serving
            java.nio.file.Files.copy(
                new java.io.File(srcUploadsDir + filename).toPath(),
                new java.io.File(targetUploadsDir + filename).toPath(),
                java.nio.file.StandardCopyOption.REPLACE_EXISTING
            );
            
            // Update user's cover URL in database
            User user = userRepository.findById(userId).orElse(null);
            if (user != null) {
                String coverUrl = "/uploads/covers/" + filename;
                user.setCoverPhotoUrl(coverUrl);
                userRepository.save(user);
                
                return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Cover photo uploaded successfully",
                    "coverUrl", coverUrl
                ));
            } else {
                return ResponseEntity.status(404).body(Map.of("error", "User not found"));
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("error", "Error uploading cover: " + e.getMessage()));
        }
    }
}


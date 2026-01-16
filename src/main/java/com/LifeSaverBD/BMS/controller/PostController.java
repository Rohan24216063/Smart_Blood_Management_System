package com.LifeSaverBD.BMS.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.LifeSaverBD.BMS.entity.Comment;
import com.LifeSaverBD.BMS.entity.Hospital;
import com.LifeSaverBD.BMS.entity.Organization;
import com.LifeSaverBD.BMS.entity.Post;
import com.LifeSaverBD.BMS.entity.PostReaction;
import com.LifeSaverBD.BMS.entity.PostShare;
import com.LifeSaverBD.BMS.entity.User;
import com.LifeSaverBD.BMS.repository.CommentRepository;
import com.LifeSaverBD.BMS.repository.HospitalRepository;
import com.LifeSaverBD.BMS.repository.OrganizationRepository;
import com.LifeSaverBD.BMS.repository.PostReactionRepository;
import com.LifeSaverBD.BMS.repository.UserRepository;
import com.LifeSaverBD.BMS.service.PostService;

import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/posts")
public class PostController {

    @Autowired
    private PostService postService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private HospitalRepository hospitalRepository;

    @Autowired
    private OrganizationRepository organizationRepository;

    @Autowired
    private PostReactionRepository postReactionRepository;

    @Autowired
    private CommentRepository commentRepository;

    // Get all posts (with filter)
    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> getAllPosts(
            @RequestParam(required = false) String filter,
            HttpSession session) {

        String accountType = (String) session.getAttribute("accountType");
        Long userId = (Long) session.getAttribute("userId");

        List<Post> posts;
        if (filter != null && !filter.isEmpty() && !"all".equals(filter)) {
            posts = postService.getPostsByType(filter);
        } else {
            posts = postService.getAllPosts();
        }

        List<Map<String, Object>> response = new ArrayList<>();
        for (Post post : posts) {
            Map<String, Object> postData = formatPostData(post, userId, accountType);
            response.add(postData);
        }

        return ResponseEntity.ok(response);
    }

    // Upload post media (photos/videos)
    @PostMapping("/upload-media")
    public ResponseEntity<Map<String, Object>> uploadPostMedia(
            @RequestParam("file") MultipartFile file,
            @RequestParam("type") String type,
            HttpSession session) {

        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Not authenticated"));
        }

        try {
            // Validate file
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "File is empty"));
            }

            // Validate file type
            String contentType = file.getContentType();
            if (type.equals("photo") && (contentType == null || !contentType.startsWith("image/"))) {
                return ResponseEntity.badRequest().body(Map.of("error", "Invalid image file"));
            }
            if (type.equals("video") && (contentType == null || !contentType.startsWith("video/"))) {
                return ResponseEntity.badRequest().body(Map.of("error", "Invalid video file"));
            }

            // Validate file size (10MB for images, 50MB for videos)
            long maxSize = type.equals("photo") ? 10 * 1024 * 1024 : 50 * 1024 * 1024;
            if (file.getSize() > maxSize) {
                return ResponseEntity.badRequest().body(Map.of("error", "File size exceeds limit"));
            }

            // Generate unique filename
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename != null && originalFilename.contains(".")
                    ? originalFilename.substring(originalFilename.lastIndexOf("."))
                    : "";
            String filename = type + "_" + userId + "_" + System.currentTimeMillis() + extension;

            // Define upload directory
            String uploadDir = type.equals("photo") ? "uploads/posts/images/" : "uploads/posts/videos/";

            // Save to both src and target directories
            String[] basePaths = {
                "src/main/resources/static/",
                "target/classes/static/"
            };

            for (String basePath : basePaths) {
                Path dirPath = Paths.get(basePath + uploadDir);
                Files.createDirectories(dirPath);

                Path filePath = dirPath.resolve(filename);
                Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
            }

            // Return the URL
            String fileUrl = "/" + uploadDir + filename;
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "url", fileUrl,
                    "type", type
            ));

        } catch (IOException e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("error", "Failed to upload file: " + e.getMessage()));
        }
    }

    // Create a new post
    @PostMapping
    public ResponseEntity<Map<String, Object>> createPost(@RequestBody Map<String, Object> postData, HttpSession session) {
        String accountType = (String) session.getAttribute("accountType");
        Long userId = (Long) session.getAttribute("userId");

        System.out.println("=== POST CREATE REQUEST ===");
        System.out.println("Account Type: " + accountType);
        System.out.println("User ID: " + userId);
        System.out.println("Post Data: " + postData);

        if (accountType == null || userId == null) {
            System.out.println("ERROR: Not authenticated - accountType: " + accountType + ", userId: " + userId);
            return ResponseEntity.status(401).body(Map.of("error", "Not authenticated"));
        }

        Post post = new Post();
        post.setContent((String) postData.get("content"));
        post.setPrivacy((String) postData.get("privacy"));

        // Store the post type category (blood-request, blood-camp, announcement)
        String postTypeCategory = (String) postData.get("postTypeCategory");
        if (postTypeCategory == null) {
            String frontendPostType = (String) postData.get("postType");
            if ("BLOOD_REQUEST".equals(frontendPostType)) {
                postTypeCategory = "blood_request";
            }
        }

        if (postTypeCategory != null) {
            post.setPostType(postTypeCategory);
        } else {
            post.setPostType(accountType.toLowerCase());
        }        // Set the author based on account type
        if ("USER".equals(accountType)) {
            Optional<User> userOpt = userRepository.findById(userId);
            userOpt.ifPresent(post::setUser);
        } else if ("HOSPITAL".equals(accountType)) {
            Optional<Hospital> hospitalOpt = hospitalRepository.findById(userId);
            hospitalOpt.ifPresent(post::setHospital);
        } else if ("ORGANIZATION".equals(accountType)) {
            Optional<Organization> orgOpt = organizationRepository.findById(userId);
            orgOpt.ifPresent(post::setOrganization);
        }

        // Handle blood request data if present
        if (postData.containsKey("bloodGroup")) {
            post.setBloodGroup((String) postData.get("bloodGroup"));
            post.setLocation((String) postData.get("location"));
            post.setContactNumber((String) postData.get("contactNumber"));

            // Handle isUrgent
            Object urgentObj = postData.get("isUrgent");
            if (urgentObj instanceof Boolean) {
                post.setIsUrgent((Boolean) urgentObj);
            } else if (urgentObj instanceof String) {
                post.setIsUrgent(Boolean.parseBoolean((String) urgentObj));
            } else {
                post.setIsUrgent(false);
            }

            if (postData.containsKey("unitsNeeded") && postData.get("unitsNeeded") != null) {
                Object unitsObj = postData.get("unitsNeeded");
                if (unitsObj instanceof Integer) {
                    post.setUnitsNeeded((Integer) unitsObj);
                } else if (unitsObj instanceof String) {
                    try {
                        String unitsStr = (String) unitsObj;
                        if (!unitsStr.isEmpty()) {
                            post.setUnitsNeeded(Integer.parseInt(unitsStr));
                        }
                    } catch (NumberFormatException e) {
                        System.err.println("Invalid unitsNeeded format: " + unitsObj);
                    }
                }
            }

            if (postData.containsKey("requiredDate") && postData.get("requiredDate") != null) {
                // Parse ISO date string (e.g., 2025-11-18T06:08:00.000Z) to LocalDateTime
                String dateStr = (String) postData.get("requiredDate");
                if (!dateStr.isEmpty()) {
                    try {
                        Instant instant = Instant.parse(dateStr);
                        post.setRequiredDate(LocalDateTime.ofInstant(instant, ZoneId.systemDefault()));
                    } catch (Exception e) {
                        // Fallback to LocalDateTime.parse if not ISO format
                        try {
                            post.setRequiredDate(LocalDateTime.parse(dateStr));
                        } catch (Exception ex) {
                            System.err.println("Invalid requiredDate format: " + dateStr);
                        }
                    }
                }
            }

            if (postData.containsKey("endDate")) {
                // Parse ISO date string for Blood Camp end date
                String endDateStr = (String) postData.get("endDate");
                try {
                    Instant instant = Instant.parse(endDateStr);
                    post.setEndDate(LocalDateTime.ofInstant(instant, ZoneId.systemDefault()));
                } catch (Exception e) {
                    // Fallback to LocalDateTime.parse if not ISO format
                    post.setEndDate(LocalDateTime.parse(endDateStr));
                }
            }
        }

        // Handle media URLs if present
        if (postData.containsKey("imageUrls")) {
            @SuppressWarnings("unchecked")
            List<String> imageUrls = (List<String>) postData.get("imageUrls");
            System.out.println("=== Saving Post with Images ===");
            System.out.println("Image URLs from request: " + imageUrls);
            post.setImageUrls(imageUrls);
        }

        if (postData.containsKey("videoUrl")) {
            String videoUrl = (String) postData.get("videoUrl");
            System.out.println("=== Saving Post with Video ===");
            System.out.println("Video URL from request: " + videoUrl);
            post.setVideoUrl(videoUrl);
        }

        if (postData.containsKey("documentUrl")) {
            post.setDocumentUrl((String) postData.get("documentUrl"));
        }

        Post savedPost = postService.createPost(post);

        // Debug: Check if media URLs are saved
        System.out.println("=== Post Saved ===");
        System.out.println("Post ID: " + savedPost.getId());
        System.out.println("Image URLs in saved post: " + savedPost.getImageUrls());
        System.out.println("Video URL in saved post: " + savedPost.getVideoUrl());

        Map<String, Object> response = formatPostData(savedPost, userId, accountType);

        return ResponseEntity.ok(response);
    }

    // Toggle like on a post
    @PostMapping("/{postId}/like")
    public ResponseEntity<Map<String, Object>> toggleLike(@PathVariable Long postId, HttpSession session) {
        String accountType = (String) session.getAttribute("accountType");
        Long userId = (Long) session.getAttribute("userId");

        if (accountType == null || userId == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Not authenticated"));
        }

        boolean liked = postService.toggleLike(postId, userId, accountType);

        Optional<Post> postOpt = postService.getPostById(postId);
        if (postOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Post post = postOpt.get();
        Long likesCount = postReactionRepository.countByPost(post);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "liked", liked,
                "likesCount", likesCount != null ? likesCount : 0
        ));
    }

    // Add comment to a post
    @PostMapping("/{postId}/comments")
    public ResponseEntity<Map<String, Object>> addComment(
            @PathVariable Long postId,
            @RequestBody Map<String, String> commentData,
            HttpSession session) {

        String accountType = (String) session.getAttribute("accountType");
        Long userId = (Long) session.getAttribute("userId");

        if (accountType == null || userId == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Not authenticated"));
        }

        String content = commentData.get("content");
        Comment comment = postService.addComment(postId, content, userId, accountType);

        if (comment == null) {
            return ResponseEntity.notFound().build();
        }

        // Get updated comments count
        Optional<Post> postOpt = postService.getPostById(postId);
        Long commentsCount = 0L;
        if (postOpt.isPresent()) {
            commentsCount = commentRepository.countByPost(postOpt.get());
        }

        Map<String, Object> response = formatCommentData(comment);
        response.put("success", true);
        response.put("commentsCount", commentsCount);
        return ResponseEntity.ok(response);
    }

    // Get comments for a post
    @GetMapping("/{postId}/comments")
    public ResponseEntity<Map<String, Object>> getComments(@PathVariable Long postId) {
        List<Comment> comments = postService.getComments(postId);
        List<Map<String, Object>> commentsList = new ArrayList<>();

        for (Comment comment : comments) {
            commentsList.add(formatCommentData(comment));
        }

        return ResponseEntity.ok(Map.of(
                "success", true,
                "comments", commentsList
        ));
    }

    // Helper method to format post data for JSON response
    private Map<String, Object> formatPostData(Post post, Long currentUserId, String accountType) {
        Map<String, Object> data = new HashMap<>();
        data.put("id", post.getId());
        data.put("content", post.getContent());
        data.put("postType", post.getPostType());
        data.put("privacy", post.getPrivacy());

        // Get actual counts from database
        Long reactionsCount = postReactionRepository.countByPost(post);
        Long commentsCount = commentRepository.countByPost(post);

        data.put("reactionsCount", reactionsCount != null ? reactionsCount : 0);
        data.put("likesCount", reactionsCount != null ? reactionsCount : 0); // Keep for backward compatibility
        data.put("commentsCount", commentsCount != null ? commentsCount : 0);
        data.put("sharesCount", post.getSharesCount() != null ? post.getSharesCount() : 0);
        data.put("createdAt", post.getCreatedAt().toString());
        data.put("timeAgo", getTimeAgo(post.getCreatedAt()));

        // Author info
        Map<String, Object> author = new HashMap<>();
        if (post.getUser() != null) {
            author.put("name", post.getUser().getName());
            author.put("email", post.getUser().getEmail());
            author.put("type", "user");
            author.put("photoUrl", post.getUser().getProfilePhotoUrl());
        } else if (post.getHospital() != null) {
            author.put("name", post.getHospital().getHospitalName());
            author.put("email", post.getHospital().getHospitalEmail());
            author.put("type", "hospital");
            author.put("photoUrl", null);
        } else if (post.getOrganization() != null) {
            author.put("name", post.getOrganization().getOrganizationName());
            author.put("email", post.getOrganization().getOrganizationEmail());
            author.put("type", "organization");
            author.put("photoUrl", null);
        }
        data.put("author", author);

        // Blood request data
        if (post.getBloodGroup() != null) {
            data.put("bloodGroup", post.getBloodGroup());
            data.put("location", post.getLocation());
            data.put("contactNumber", post.getContactNumber());
            data.put("isUrgent", post.getIsUrgent());
            data.put("unitsNeeded", post.getUnitsNeeded());
            if (post.getRequiredDate() != null) {
                data.put("requiredDate", post.getRequiredDate().toString());
            }
        }

        // Media
        data.put("imageUrls", post.getImageUrls());
        data.put("videoUrl", post.getVideoUrl());
        data.put("documentUrl", post.getDocumentUrl());

        // Debug: Log media data being sent to frontend
        System.out.println("=== formatPostData - Post ID: " + post.getId() + " ===");
        System.out.println("Image URLs being sent: " + post.getImageUrls());
        System.out.println("Video URL being sent: " + post.getVideoUrl());

        // Check if current user reacted to this post
        if (currentUserId != null && "USER".equals(accountType)) {
            Optional<User> userOpt = userRepository.findById(currentUserId);
            if (userOpt.isPresent()) {
                Optional<PostReaction> reaction = postReactionRepository.findByPostAndUser(post, userOpt.get());
                data.put("isLiked", reaction.isPresent());
                if (reaction.isPresent()) {
                    data.put("userReaction", reaction.get().getReactionType().toString());
                }
            } else {
                data.put("isLiked", false);
            }
        } else {
            data.put("isLiked", false);
        }

        return data;
    }

    // Helper method to format comment data
    private Map<String, Object> formatCommentData(Comment comment) {
        Map<String, Object> data = new HashMap<>();
        data.put("id", comment.getId());
        data.put("content", comment.getContent());
        data.put("likesCount", comment.getLikesCount());
        data.put("createdAt", comment.getCreatedAt().toString());
        data.put("timeAgo", getTimeAgo(comment.getCreatedAt()));

        // Author info
        String authorName = "Unknown";
        String authorPhotoUrl = null;
        if (comment.getUser() != null) {
            authorName = comment.getUser().getName();
            authorPhotoUrl = comment.getUser().getProfilePhotoUrl();
        } else if (comment.getHospital() != null) {
            authorName = comment.getHospital().getHospitalName();
        } else if (comment.getOrganization() != null) {
            authorName = comment.getOrganization().getOrganizationName();
        }
        data.put("authorName", authorName);
        data.put("authorPhotoUrl", authorPhotoUrl);

        return data;
    }

    // Helper method to calculate "time ago"
    private String getTimeAgo(LocalDateTime dateTime) {
        LocalDateTime now = LocalDateTime.now();

        long minutes = ChronoUnit.MINUTES.between(dateTime, now);
        if (minutes < 1) {
            return "Just now";
        }
        if (minutes < 60) {
            return minutes + " minutes ago";
        }

        long hours = ChronoUnit.HOURS.between(dateTime, now);
        if (hours < 24) {
            return hours + " hours ago";
        }

        long days = ChronoUnit.DAYS.between(dateTime, now);
        if (days < 7) {
            return days + " days ago";
        }

        long weeks = days / 7;
        if (weeks < 4) {
            return weeks + " weeks ago";
        }

        long months = ChronoUnit.MONTHS.between(dateTime, now);
        if (months < 12) {
            return months + " months ago";
        }

        long years = ChronoUnit.YEARS.between(dateTime, now);
        return years + " years ago";
    }

    // Get single post by ID
    @GetMapping("/{postId}")
    public ResponseEntity<Map<String, Object>> getPost(@PathVariable Long postId, HttpSession session) {
        String accountType = (String) session.getAttribute("accountType");
        Long userId = (Long) session.getAttribute("userId");

        Optional<Post> postOpt = postService.getPostById(postId);
        if (postOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Post post = postOpt.get();
        Map<String, Object> response = formatPostData(post, userId, accountType);
        return ResponseEntity.ok(response);
    }

    // Update post content
    @PutMapping("/{postId}")
    public ResponseEntity<Map<String, Object>> updatePost(
            @PathVariable Long postId,
            @RequestBody Map<String, String> updateData,
            HttpSession session) {

        String accountType = (String) session.getAttribute("accountType");
        Long userId = (Long) session.getAttribute("userId");

        if (accountType == null || userId == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Not authenticated"));
        }

        Optional<Post> postOpt = postService.getPostById(postId);
        if (postOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Post post = postOpt.get();

        // Check if user is the author
        if (!"USER".equals(accountType) || !post.getUser().getId().equals(userId)) {
            return ResponseEntity.status(403).body(Map.of("error", "You can only edit your own posts"));
        }

        // Update content
        if (updateData.containsKey("content")) {
            post.setContent(updateData.get("content"));
        }

        Post updatedPost = postService.updatePost(post);
        Map<String, Object> response = formatPostData(updatedPost, userId, accountType);

        return ResponseEntity.ok(response);
    }

    // Update post privacy
    @PutMapping("/{postId}/privacy")
    public ResponseEntity<Map<String, Object>> updatePrivacy(
            @PathVariable Long postId,
            @RequestBody Map<String, String> privacyData,
            HttpSession session) {

        String accountType = (String) session.getAttribute("accountType");
        Long userId = (Long) session.getAttribute("userId");

        if (accountType == null || userId == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Not authenticated"));
        }

        Optional<Post> postOpt = postService.getPostById(postId);
        if (postOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Post post = postOpt.get();

        // Check if user is the author
        if (!"USER".equals(accountType) || !post.getUser().getId().equals(userId)) {
            return ResponseEntity.status(403).body(Map.of("error", "You can only edit your own posts"));
        }

        // Update privacy
        if (privacyData.containsKey("privacy")) {
            post.setPrivacy(privacyData.get("privacy"));
        }

        Post updatedPost = postService.updatePost(post);
        Map<String, Object> response = formatPostData(updatedPost, userId, accountType);

        return ResponseEntity.ok(response);
    }

    // Delete post
    @DeleteMapping("/{postId}")
    public ResponseEntity<Map<String, Object>> deletePost(@PathVariable Long postId, HttpSession session) {
        String accountType = (String) session.getAttribute("accountType");
        Long userId = (Long) session.getAttribute("userId");

        if (accountType == null || userId == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Not authenticated"));
        }

        Optional<Post> postOpt = postService.getPostById(postId);
        if (postOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Post post = postOpt.get();

        // Check if user is the author
        if (!"USER".equals(accountType) || !post.getUser().getId().equals(userId)) {
            return ResponseEntity.status(403).body(Map.of("error", "You can only delete your own posts"));
        }

        postService.deletePost(postId);

        return ResponseEntity.ok(Map.of("success", true, "message", "Post deleted successfully"));
    }

    // ========== NEW REACTION ENDPOINTS ==========
    /**
     * Toggle reaction on a post
     */
    @PostMapping("/{postId}/react")
    public ResponseEntity<Map<String, Object>> toggleReaction(
            @PathVariable Long postId,
            @RequestBody Map<String, String> requestBody,
            HttpSession session) {

        Long userId = (Long) session.getAttribute("userId");
        String accountType = (String) session.getAttribute("accountType");

        if (userId == null || !"USER".equals(accountType)) {
            return ResponseEntity.status(401).body(Map.of("error", "Not authenticated"));
        }

        try {
            String reactionType = requestBody.get("reactionType");
            if (reactionType == null || reactionType.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Reaction type is required"));
            }

            PostReaction.ReactionType type = PostReaction.ReactionType.valueOf(reactionType.toUpperCase());
            String result = postService.toggleReaction(postId, userId, type);

            Optional<Post> postOpt = postService.getPostById(postId);
            if (postOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            Post post = postOpt.get();
            List<PostReaction> reactions = postService.getPostReactions(postId);

            // Get reaction counts by type
            Map<String, Long> reactionCounts = new HashMap<>();
            for (PostReaction reaction : reactions) {
                String typeName = reaction.getReactionType().name();
                reactionCounts.put(typeName, reactionCounts.getOrDefault(typeName, 0L) + 1);
            }

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("reacted", result != null);
            response.put("reactionType", result);
            response.put("totalCount", reactions.size());
            response.put("reactionCounts", reactionCounts);

            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", "Invalid reaction type"));
        }
    }

    /**
     * Get reactions for a post
     */
    @GetMapping("/{postId}/reactions")
    public ResponseEntity<Map<String, Object>> getPostReactions(
            @PathVariable Long postId,
            HttpSession session) {

        Long userId = (Long) session.getAttribute("userId");

        List<PostReaction> reactions = postService.getPostReactions(postId);
        PostReaction.ReactionType userReaction = null;

        if (userId != null) {
            userReaction = postService.getUserReaction(postId, userId);
        }

        // Get reaction counts by type
        Map<String, Long> reactionCounts = new HashMap<>();
        for (PostReaction reaction : reactions) {
            String typeName = reaction.getReactionType().name();
            reactionCounts.put(typeName, reactionCounts.getOrDefault(typeName, 0L) + 1);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("reactions", formatReactionsData(reactions));
        response.put("userReaction", userReaction != null ? userReaction.name() : null);
        response.put("totalCount", reactions.size());
        response.put("reactionCounts", reactionCounts);

        return ResponseEntity.ok(response);
    }

    // ========== SHARE ENDPOINTS ==========
    /**
     * Share a post
     */
    @PostMapping("/{postId}/share")
    public ResponseEntity<Map<String, Object>> sharePost(
            @PathVariable Long postId,
            @RequestBody(required = false) Map<String, String> requestBody,
            HttpSession session) {

        Long userId = (Long) session.getAttribute("userId");
        String accountType = (String) session.getAttribute("accountType");

        if (userId == null || !"USER".equals(accountType)) {
            return ResponseEntity.status(401).body(Map.of("error", "Not authenticated"));
        }

        String shareMessage = requestBody != null ? requestBody.get("message") : null;

        PostShare share = postService.sharePost(postId, userId, shareMessage);

        if (share == null) {
            return ResponseEntity.notFound().build();
        }

        Optional<Post> postOpt = postService.getPostById(postId);
        if (postOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("shared", true);
        response.put("sharesCount", postOpt.get().getSharesCount());

        return ResponseEntity.ok(response);
    }

    /**
     * Get shares for a post
     */
    @GetMapping("/{postId}/shares")
    public ResponseEntity<Map<String, Object>> getPostShares(@PathVariable Long postId) {
        List<PostShare> shares = postService.getPostShares(postId);

        List<Map<String, Object>> sharesData = new ArrayList<>();
        for (PostShare share : shares) {
            Map<String, Object> shareData = new HashMap<>();
            shareData.put("id", share.getId());
            shareData.put("sharedBy", share.getSharedByUser().getName());
            shareData.put("sharedAt", getTimeAgo(share.getSharedAt()));
            shareData.put("message", share.getShareMessage());
            sharesData.add(shareData);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("shares", sharesData);
        response.put("totalCount", shares.size());

        return ResponseEntity.ok(response);
    }

    // ========== HELPER METHODS FOR REACTIONS ==========
    private Map<String, Object> formatReactionsData(List<PostReaction> reactions) {
        Map<String, Integer> reactionCounts = new HashMap<>();
        List<Map<String, String>> reactionUsers = new ArrayList<>();

        for (PostReaction reaction : reactions) {
            String type = reaction.getReactionType().name();
            reactionCounts.put(type, reactionCounts.getOrDefault(type, 0) + 1);

            Map<String, String> userData = new HashMap<>();
            userData.put("name", reaction.getUser().getName());
            userData.put("type", type);
            reactionUsers.add(userData);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("counts", reactionCounts);
        result.put("users", reactionUsers);

        return result;
    }
}

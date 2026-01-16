package com.LifeSaverBD.BMS.controller;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.LifeSaverBD.BMS.entity.BloodInventory;
import com.LifeSaverBD.BMS.entity.BloodRequest;
import com.LifeSaverBD.BMS.entity.BloodRequest.RequestStatus;
import com.LifeSaverBD.BMS.entity.Connection;
import com.LifeSaverBD.BMS.entity.Hospital;
import com.LifeSaverBD.BMS.entity.HospitalDonor;
import com.LifeSaverBD.BMS.entity.Organization;
import com.LifeSaverBD.BMS.entity.Post;
import com.LifeSaverBD.BMS.entity.User;
import com.LifeSaverBD.BMS.repository.BloodRequestRepository;
import com.LifeSaverBD.BMS.repository.HospitalDonorRepository;
import com.LifeSaverBD.BMS.repository.HospitalRepository;
import com.LifeSaverBD.BMS.repository.OrganizationRepository;
import com.LifeSaverBD.BMS.repository.UserRepository;
import com.LifeSaverBD.BMS.service.ConnectionService;
import com.LifeSaverBD.BMS.service.MessageService;
import com.LifeSaverBD.BMS.service.PostService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/hospital")
public class HospitalController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private HospitalRepository hospitalRepository;

    @Autowired
    private OrganizationRepository organizationRepository;

    @Autowired
    private PostService postService;

    @Autowired
    private ConnectionService connectionService;

    @Autowired
    private MessageService messageService;

    @Autowired
    private HospitalDonorRepository hospitalDonorRepository;

    @Autowired
    private BloodRequestRepository bloodRequestRepository;

    @Autowired
    private com.LifeSaverBD.BMS.repository.DonationHistoryRepository donationHistoryRepository;

    @Autowired
    private com.LifeSaverBD.BMS.repository.CampaignRepository campaignRepository;

    @Autowired
    private com.LifeSaverBD.BMS.repository.BloodInventoryRepository bloodInventoryRepository;

    /**
     * Hospital Dashboard/Newsfeed
     */
    @GetMapping("/dashboard")
    public String hospitalDashboard(HttpSession session, Model model) {
        model.addAttribute("currentPage", "dashboard"); // Set current page
        return hospitalNewsfeed(session, model);
    }

    @GetMapping("/newsfeed")
    public String hospitalNewsfeed(HttpSession session, Model model) {
        User loggedInUser = (User) session.getAttribute("user");

        if (loggedInUser == null) {
            return "redirect:/login";
        }

        // Verify user is a hospital
        if (loggedInUser.getRole() != User.UserRole.HOSPITAL) {
            return "redirect:/user/dashboard";
        }

        // Fetch all posts for newsfeed
        List<Post> posts = postService.getAllPosts();
        System.out.println("🏥 HOSPITAL DASHBOARD - Total posts fetched: " + (posts != null ? posts.size() : "null"));
        if (posts != null && !posts.isEmpty()) {
            posts.forEach(post -> {
                System.out.println("   - Post ID: " + post.getId() + ", Type: " + post.getPostType());
                System.out.println("     User: " + (post.getUser() != null ? post.getUser().getName() : "null"));
                System.out.println("     Hospital: " + (post.getHospital() != null ? post.getHospital().getHospitalName() : "null"));
                System.out.println("     Organization: " + (post.getOrganization() != null ? post.getOrganization().getOrganizationName() : "null"));
            });
        }

        model.addAttribute("user", loggedInUser);
        model.addAttribute("posts", posts);
        model.addAttribute("notificationCount", 5); // TODO: Fetch real notification count
        model.addAttribute("currentPage", "newsfeed"); // For navigation active state

        return "hospital/Hospital_Newsfeed";
    }

    /**
     * Create Blood Request Page
     */
    @GetMapping("/create-request")
    public String createRequest(HttpSession session, Model model) {
        User loggedInUser = (User) session.getAttribute("user");

        if (loggedInUser == null) {
            return "redirect:/login";
        }

        if (loggedInUser.getRole() != User.UserRole.HOSPITAL) {
            return "redirect:/user/dashboard";
        }

        model.addAttribute("user", loggedInUser);
        model.addAttribute("currentPage", "create-request");

        return "hospital/create-request";
    }

    /**
     * Blood Inventory Page
     */
    @GetMapping("/inventory")
    public String inventory(HttpSession session, Model model) {
        User loggedInUser = (User) session.getAttribute("user");

        if (loggedInUser == null) {
            return "redirect:/login";
        }

        if (loggedInUser.getRole() != User.UserRole.HOSPITAL) {
            return "redirect:/user/dashboard";
        }

        model.addAttribute("user", loggedInUser);
        model.addAttribute("currentPage", "inventory");

        return "hospital/inventory";
    }

    /**
     * Available Donors Page
     */
    @GetMapping("/donors")
    public String donors(HttpSession session, Model model) {
        User loggedInUser = (User) session.getAttribute("user");

        if (loggedInUser == null) {
            return "redirect:/login";
        }

        if (loggedInUser.getRole() != User.UserRole.HOSPITAL) {
            return "redirect:/user/dashboard";
        }

        model.addAttribute("user", loggedInUser);
        model.addAttribute("currentPage", "donors");

        return "hospital/donors";
    }

    /**
     * Blood Campaigns Page
     */
    @GetMapping("/campaigns")
    public String campaigns(HttpSession session, Model model) {
        User loggedInUser = (User) session.getAttribute("user");

        if (loggedInUser == null) {
            return "redirect:/login";
        }

        if (loggedInUser.getRole() != User.UserRole.HOSPITAL) {
            return "redirect:/user/dashboard";
        }

        model.addAttribute("user", loggedInUser);

        return "hospital/campaigns";
    }

    /**
     * Request History Page
     */
    @GetMapping("/history")
    public String history(HttpSession session, Model model) {
        User loggedInUser = (User) session.getAttribute("user");

        if (loggedInUser == null) {
            return "redirect:/login";
        }

        if (loggedInUser.getRole() != User.UserRole.HOSPITAL) {
            return "redirect:/user/dashboard";
        }

        model.addAttribute("user", loggedInUser);

        return "hospital/history";
    }

    /**
     * Analytics Page
     */
    @GetMapping("/analytics")
    public String analytics(HttpSession session, Model model) {
        User loggedInUser = (User) session.getAttribute("user");

        if (loggedInUser == null) {
            return "redirect:/login";
        }

        if (loggedInUser.getRole() != User.UserRole.HOSPITAL) {
            return "redirect:/user/dashboard";
        }

        model.addAttribute("user", loggedInUser);

        return "hospital/analytics";
    }

    /**
     * Settings Page
     */
    @GetMapping("/settings")
    public String settings(HttpSession session, Model model) {
        User loggedInUser = (User) session.getAttribute("user");

        if (loggedInUser == null) {
            return "redirect:/login";
        }

        if (loggedInUser.getRole() != User.UserRole.HOSPITAL) {
            return "redirect:/user/dashboard";
        }

        model.addAttribute("user", loggedInUser);

        return "hospital/settings";
    }

    /**
     * Profile Page
     */
    @GetMapping("/profile")
    public String profile(HttpSession session, Model model) {
        User loggedInUser = (User) session.getAttribute("user");

        if (loggedInUser == null) {
            return "redirect:/login";
        }

        if (loggedInUser.getRole() != User.UserRole.HOSPITAL) {
            return "redirect:/user/dashboard";
        }

        // Get hospital details
        Long hospitalId = (Long) session.getAttribute("hospitalId");
        Hospital hospital = hospitalRepository.findById(hospitalId).orElse(null);

        if (hospital == null) {
            return "redirect:/login";
        }

        // Get hospital posts
        List<Post> allPosts = postService.getAllPosts();
        List<Post> hospitalPosts = allPosts.stream()
                .filter(post -> post.getHospital() != null && post.getHospital().getId().equals(hospitalId))
                .toList();

        // Calculate stats
        long totalBloodRequests = hospitalPosts.stream()
                .filter(post -> post.getBloodGroup() != null)
                .count();

        long totalBloodCamps = hospitalPosts.stream()
                .filter(post -> "blood-camp".equals(post.getPostType()))
                .count();

        // Add data to model
        model.addAttribute("user", loggedInUser);
        model.addAttribute("hospital", hospital);
        model.addAttribute("posts", hospitalPosts);
        model.addAttribute("totalPosts", hospitalPosts.size());
        model.addAttribute("totalBloodRequests", totalBloodRequests);
        model.addAttribute("totalBloodCamps", totalBloodCamps);
        model.addAttribute("currentPage", "profile");

        return "hospital/Hospital_Profile";
    }

    /**
     * Notifications Page
     */
    @GetMapping("/notifications")
    public String notifications(HttpSession session, Model model) {
        User loggedInUser = (User) session.getAttribute("user");

        if (loggedInUser == null) {
            return "redirect:/login";
        }

        if (loggedInUser.getRole() != User.UserRole.HOSPITAL) {
            return "redirect:/user/dashboard";
        }

        model.addAttribute("user", loggedInUser);
        model.addAttribute("notificationCount", 5);

        return "hospital/notifications";
    }

    /**
     * Connected Network Page
     */
    @GetMapping("/connected")
    public String connected(HttpSession session, Model model) {
        User loggedInUser = (User) session.getAttribute("user");

        if (loggedInUser == null) {
            return "redirect:/login";
        }

        if (loggedInUser.getRole() != User.UserRole.HOSPITAL) {
            return "redirect:/user/dashboard";
        }

        Long hospitalId = loggedInUser.getId();
        String entityType = "HOSPITAL";

        // Get connection counts
        Long connectedUsers = connectionService.countConnectionsByType(hospitalId, entityType, "USER");
        Long connectedHospitals = connectionService.countConnectionsByType(hospitalId, entityType, "HOSPITAL");
        Long connectedOrganizations = connectionService.countConnectionsByType(hospitalId, entityType, "ORGANIZATION");

        // Get all connections with details
        List<Connection> allConnections = connectionService.getAllConnections(hospitalId, entityType);
        List<Map<String, Object>> connectionDetails = new ArrayList<>();
        for (Connection conn : allConnections) {
            connectionDetails.add(connectionService.getConnectionDetails(conn, hospitalId, entityType));
        }

        // Get suggestions (not connected yet)
        List<User> suggestedUsers = connectionService.getSuggestedUsers(hospitalId, entityType);
        List<Hospital> suggestedHospitals = connectionService.getSuggestedHospitals(hospitalId, entityType);
        List<Organization> suggestedOrganizations = connectionService.getSuggestedOrganizations(hospitalId, entityType);

        model.addAttribute("user", loggedInUser);
        model.addAttribute("connectedUsers", connectedUsers);
        model.addAttribute("connectedHospitals", connectedHospitals);
        model.addAttribute("connectedOrganizations", connectedOrganizations);
        model.addAttribute("connections", connectionDetails);
        model.addAttribute("suggestedUsers", suggestedUsers);
        model.addAttribute("suggestedHospitals", suggestedHospitals);
        model.addAttribute("suggestedOrganizations", suggestedOrganizations);
        model.addAttribute("currentPage", "connected");

        return "hospital/Hospital_Connected";
    }

    /**
     * Create Post API for Hospital
     */
    @PostMapping("/newsfeed/create-post")
    @org.springframework.web.bind.annotation.ResponseBody
    public ResponseEntity<String> createPost(@RequestBody Map<String, Object> postData, HttpSession session) {
        try {
            User loggedInUser = (User) session.getAttribute("user");

            if (loggedInUser == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User not logged in");
            }

            if (loggedInUser.getRole() != User.UserRole.HOSPITAL) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Only hospitals can create posts");
            }

            // Get hospital ID from session (more reliable than User object)
            Long hospitalId = (Long) session.getAttribute("hospitalId");
            if (hospitalId == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Hospital ID not found in session");
            }

            // Get hospital from database
            Hospital hospital = hospitalRepository.findById(hospitalId)
                    .orElseThrow(() -> new RuntimeException("Hospital not found with ID: " + hospitalId));

            // Create new post
            Post post = new Post();
            post.setContent((String) postData.get("content"));
            post.setPostType((String) postData.get("postType"));
            post.setPrivacy((String) postData.get("privacy"));
            post.setHospital(hospital);
            post.setCreatedAt(LocalDateTime.now());
            post.setLikesCount(0);
            post.setCommentsCount(0);
            post.setSharesCount(0);

            // Handle blood request fields
            if ("blood-request".equals(postData.get("postType"))) {
                post.setBloodGroup((String) postData.get("bloodGroup"));
                post.setUnitsNeeded(postData.get("unitsNeeded") != null
                        ? Integer.parseInt(postData.get("unitsNeeded").toString()) : 1);
                post.setLocation((String) postData.get("location"));
                post.setContactNumber((String) postData.get("contactNumber"));
                post.setIsUrgent(Boolean.TRUE.equals(postData.get("isUrgent")));

                // Parse requiredDate
                String requiredDateStr = (String) postData.get("requiredDate");
                if (requiredDateStr != null && !requiredDateStr.isEmpty()) {
                    LocalDateTime requiredDate = LocalDateTime.parse(requiredDateStr,
                            DateTimeFormatter.ISO_LOCAL_DATE_TIME);
                    post.setRequiredDate(requiredDate);
                }
            }

            // Handle blood camp fields
            if ("blood-camp".equals(postData.get("postType"))) {
                post.setLocation((String) postData.get("location"));
                post.setContactNumber((String) postData.get("contactNumber"));

                // Parse dates
                String requiredDateStr = (String) postData.get("requiredDate");
                if (requiredDateStr != null && !requiredDateStr.isEmpty()) {
                    LocalDateTime startDate = LocalDateTime.parse(requiredDateStr,
                            DateTimeFormatter.ISO_LOCAL_DATE_TIME);
                    post.setRequiredDate(startDate);
                }

                String endDateStr = (String) postData.get("endDate");
                if (endDateStr != null && !endDateStr.isEmpty()) {
                    LocalDateTime endDate = LocalDateTime.parse(endDateStr,
                            DateTimeFormatter.ISO_LOCAL_DATE_TIME);
                    post.setEndDate(endDate);
                }
            }

            // Save post using PostService
            Post savedPost = postService.createPost(post);

            System.out.println("✅ Hospital Post Created Successfully!");
            System.out.println("   - Post ID: " + savedPost.getId());
            System.out.println("   - Type: " + savedPost.getPostType());
            System.out.println("   - Hospital: " + hospital.getHospitalName());
            System.out.println("   - Content: " + savedPost.getContent());
            if (savedPost.getBloodGroup() != null) {
                System.out.println("   - Blood Group: " + savedPost.getBloodGroup());
            }

            return ResponseEntity.ok("Post created successfully");

        } catch (Exception e) {
            System.err.println("❌ Error creating hospital post: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error creating post: " + e.getMessage());
        }
    }

    // Edit Post
    @PutMapping("/post/{postId}/edit")
    @ResponseBody
    public ResponseEntity<String> editPost(@PathVariable Long postId,
            @RequestBody Map<String, String> requestBody,
            HttpSession session) {
        try {
            Long hospitalId = (Long) session.getAttribute("hospitalId");
            if (hospitalId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Not logged in");
            }

            Post post = postService.getPostByIdDirect(postId);
            if (post == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Post not found");
            }

            // Verify post belongs to this hospital
            if (!post.getHospital().getId().equals(hospitalId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Not authorized");
            }

            String newContent = requestBody.get("content");
            if (newContent != null && !newContent.trim().isEmpty()) {
                post.setContent(newContent.trim());
                postService.updatePost(post);
                return ResponseEntity.ok("Post updated successfully");
            }

            return ResponseEntity.badRequest().body("Invalid content");

        } catch (Exception e) {
            System.err.println("❌ Error editing post: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error editing post: " + e.getMessage());
        }
    }

    // Delete Post
    @DeleteMapping("/post/{postId}/delete")
    @ResponseBody
    public ResponseEntity<String> deletePost(@PathVariable Long postId, HttpSession session) {
        try {
            Long hospitalId = (Long) session.getAttribute("hospitalId");
            if (hospitalId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Not logged in");
            }

            Post post = postService.getPostByIdDirect(postId);
            if (post == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Post not found");
            }

            // Verify post belongs to this hospital
            if (!post.getHospital().getId().equals(hospitalId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Not authorized");
            }

            postService.deletePost(postId);
            return ResponseEntity.ok("Post deleted successfully");

        } catch (Exception e) {
            System.err.println("❌ Error deleting post: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error deleting post: " + e.getMessage());
        }
    }

    // Save Post (bookmark)
    @PostMapping("/post/{postId}/save")
    @ResponseBody
    public ResponseEntity<String> savePost(@PathVariable Long postId, HttpSession session) {
        try {
            Long hospitalId = (Long) session.getAttribute("hospitalId");
            if (hospitalId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Not logged in");
            }

            Post post = postService.getPostByIdDirect(postId);
            if (post == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Post not found");
            }

            // TODO: Implement saved posts feature
            // For now, just return success
            System.out.println("📌 Post saved by hospital " + hospitalId + ": Post ID " + postId);
            return ResponseEntity.ok("Post saved successfully");

        } catch (Exception e) {
            System.err.println("❌ Error saving post: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error saving post: " + e.getMessage());
        }
    }

    // Report Post
    @PostMapping("/post/{postId}/report")
    @ResponseBody
    public ResponseEntity<String> reportPost(@PathVariable Long postId,
            @RequestBody Map<String, String> requestBody,
            HttpSession session) {
        try {
            Long hospitalId = (Long) session.getAttribute("hospitalId");
            if (hospitalId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Not logged in");
            }

            Post post = postService.getPostByIdDirect(postId);
            if (post == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Post not found");
            }

            String reason = requestBody.get("reason");
            // TODO: Implement report system with database storage
            System.out.println("🚩 Post reported by hospital " + hospitalId);
            System.out.println("   - Post ID: " + postId);
            System.out.println("   - Reason: " + reason);

            return ResponseEntity.ok("Post reported successfully");

        } catch (Exception e) {
            System.err.println("❌ Error reporting post: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error reporting post: " + e.getMessage());
        }
    }

    /**
     * Send Connection Request API
     */
    @PostMapping("/connection/send")
    @ResponseBody
    public ResponseEntity<?> sendConnectionRequest(@RequestBody Map<String, Object> requestData, HttpSession session) {
        try {
            Hospital loggedInHospital = (Hospital) session.getAttribute("hospital");
            if (loggedInHospital == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Not logged in");
            }

            Long receiverId = Long.parseLong(requestData.get("receiverId").toString());
            String receiverType = requestData.get("receiverType").toString();

            Connection connection = connectionService.sendConnectionRequest(
                    loggedInHospital.getId(), "HOSPITAL", receiverId, receiverType
            );

            return ResponseEntity.ok(Map.of(
                    "message", "Connection request sent successfully",
                    "connectionId", connection.getId(),
                    "status", connection.getStatus()
            ));

        } catch (Exception e) {
            System.err.println("❌ Error sending connection request: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error: " + e.getMessage());
        }
    }

    /**
     * Accept Connection Request API
     */
    @PostMapping("/connection/accept/{connectionId}")
    @ResponseBody
    public ResponseEntity<?> acceptConnection(@PathVariable Long connectionId, HttpSession session) {
        try {
            Hospital loggedInHospital = (Hospital) session.getAttribute("hospital");
            if (loggedInHospital == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Not logged in");
            }

            Connection connection = connectionService.acceptConnection(connectionId);
            if (connection != null) {
                return ResponseEntity.ok(Map.of(
                        "message", "Connection accepted successfully",
                        "status", connection.getStatus()
                ));
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Connection not found");
            }

        } catch (Exception e) {
            System.err.println("❌ Error accepting connection: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error: " + e.getMessage());
        }
    }

    /**
     * Remove Connection API
     */
    @DeleteMapping("/connection/remove/{connectionId}")
    @ResponseBody
    public ResponseEntity<?> removeConnection(@PathVariable Long connectionId, HttpSession session) {
        try {
            Hospital loggedInHospital = (Hospital) session.getAttribute("hospital");
            if (loggedInHospital == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Not logged in");
            }

            connectionService.removeConnection(connectionId);
            return ResponseEntity.ok(Map.of("message", "Connection removed successfully"));

        } catch (Exception e) {
            System.err.println("❌ Error removing connection: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error: " + e.getMessage());
        }
    }

    // ==================== MESSENGER ENDPOINTS ====================
    /**
     * Show Messenger Page (Only Users, No Hospital/Organization)
     */
    @GetMapping("/messenger")
    public String showMessengerPage(HttpSession session, Model model) {
        // Check if user is logged in as hospital
        User loggedInUser = (User) session.getAttribute("user");
        if (loggedInUser == null) {
            return "redirect:/login";
        }

        // Verify user is a hospital
        if (loggedInUser.getRole() != User.UserRole.HOSPITAL) {
            return "redirect:/user/dashboard";
        }

        // Get hospital ID from session
        Long hospitalId = (Long) session.getAttribute("hospitalId");
        if (hospitalId == null) {
            return "redirect:/login";
        }

        // Fetch hospital details
        Hospital hospital = hospitalRepository.findById(hospitalId).orElse(null);
        if (hospital == null) {
            return "redirect:/login";
        }

        model.addAttribute("user", loggedInUser);
        model.addAttribute("hospital", hospital);
        model.addAttribute("currentPage", "messenger");

        return "hospital/Hospital_Messenger";
    }

    /**
     * Get Messenger Contacts (Only Users)
     */
    @GetMapping("/api/messenger/contacts")
    @ResponseBody
    public ResponseEntity<?> getMessengerContacts(HttpSession session) {
        try {
            // Get logged in user
            User hospitalUser = (User) session.getAttribute("user");
            if (hospitalUser == null || hospitalUser.getRole() != User.UserRole.HOSPITAL) {
                return ResponseEntity.ok(Map.of("success", false, "message", "Not authenticated"));
            }

            // Get all contacts (only regular users, not hospitals/organizations)
            List<Map<String, Object>> contacts = messageService.getAllContacts(hospitalUser);

            // Filter to only include regular users (exclude hospitals and organizations)
            List<Map<String, Object>> userContacts = contacts.stream()
                    .filter(contact -> {
                        // Only include users (not hospitals or organizations)
                        return true; // MessageService already returns only users
                    })
                    .collect(Collectors.toList());

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "contacts", userContacts
            ));

        } catch (Exception e) {
            System.err.println("❌ Error getting messenger contacts: " + e.getMessage());
            return ResponseEntity.ok(Map.of("success", false, "message", "Error: " + e.getMessage()));
        }
    }

    /**
     * Get Conversation with User
     */
    @GetMapping("/api/messenger/conversation/{userId}")
    @ResponseBody
    public ResponseEntity<?> getConversation(@PathVariable Long userId, HttpSession session) {
        try {
            // Get logged in user
            User hospitalUser = (User) session.getAttribute("user");
            if (hospitalUser == null || hospitalUser.getRole() != User.UserRole.HOSPITAL) {
                return ResponseEntity.ok(Map.of("success", false, "message", "Not authenticated"));
            }

            User contactUser = userRepository.findById(userId).orElse(null);
            if (contactUser == null) {
                return ResponseEntity.ok(Map.of("success", false, "message", "User not found"));
            }

            // Get formatted conversation
            List<Map<String, Object>> messages = messageService.getFormattedConversation(hospitalUser, contactUser);

            // Mark messages as read
            messageService.markMessagesAsRead(hospitalUser, contactUser);

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "messages", messages,
                    "contact", Map.of(
                            "id", contactUser.getId(),
                            "name", contactUser.getName(),
                            "email", contactUser.getEmail()
                    )
            ));

        } catch (Exception e) {
            System.err.println("❌ Error getting conversation: " + e.getMessage());
            return ResponseEntity.ok(Map.of("success", false, "message", "Error: " + e.getMessage()));
        }
    }

    /**
     * Send Message to User
     */
    @PostMapping("/api/messenger/send")
    @ResponseBody
    public ResponseEntity<?> sendMessage(@RequestBody Map<String, Object> messageData, HttpSession session) {
        try {
            // Get logged in user
            User hospitalUser = (User) session.getAttribute("user");
            if (hospitalUser == null || hospitalUser.getRole() != User.UserRole.HOSPITAL) {
                return ResponseEntity.ok(Map.of("success", false, "message", "Not authenticated"));
            }

            Long receiverId = Long.parseLong(messageData.get("receiverId").toString());
            User receiver = userRepository.findById(receiverId).orElse(null);
            if (receiver == null) {
                return ResponseEntity.ok(Map.of("success", false, "message", "Receiver not found"));
            }

            String content = messageData.get("content").toString();
            String messageType = messageData.getOrDefault("messageType", "TEXT").toString();

            // Send message
            com.LifeSaverBD.BMS.entity.Message message = messageService.sendMessage(hospitalUser, receiver, content, messageType);

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Message sent successfully",
                    "messageId", message.getId(),
                    "createdAt", message.getCreatedAt().toString()
            ));

        } catch (Exception e) {
            System.err.println("❌ Error sending message: " + e.getMessage());
            return ResponseEntity.ok(Map.of("success", false, "message", "Error: " + e.getMessage()));
        }
    }

    /**
     * Search Users for New Chat (Only Regular Users)
     */
    @GetMapping("/api/messenger/search-users")
    @ResponseBody
    public ResponseEntity<?> searchUsers(@org.springframework.web.bind.annotation.RequestParam String query, HttpSession session) {
        try {
            // Get logged in user
            User hospitalUser = (User) session.getAttribute("user");
            if (hospitalUser == null || hospitalUser.getRole() != User.UserRole.HOSPITAL) {
                return ResponseEntity.ok(Map.of("success", false, "message", "Not authenticated"));
            }

            // Search only regular users (not hospitals or organizations)
            List<User> users = userRepository.findAll().stream()
                    .filter(u -> u.getRole() == User.UserRole.USER
                    && // Only regular users
                    u.getName() != null
                    && u.getName().toLowerCase().contains(query.toLowerCase()))
                    .limit(15)
                    .collect(Collectors.toList());

            List<Map<String, Object>> userList = users.stream()
                    .map(u -> {
                        Map<String, Object> userMap = new HashMap<>();
                        userMap.put("id", u.getId());
                        userMap.put("name", u.getName());
                        userMap.put("email", u.getEmail());
                        return userMap;
                    })
                    .collect(Collectors.toList());

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "users", userList
            ));

        } catch (Exception e) {
            System.err.println("❌ Error searching users: " + e.getMessage());
            return ResponseEntity.ok(Map.of("success", false, "message", "Error: " + e.getMessage()));
        }
    }

    /**
     * Get Unread Message Count
     */
    @GetMapping("/api/messenger/unread-count")
    @ResponseBody
    public ResponseEntity<?> getUnreadMessageCount(HttpSession session) {
        try {
            // Get logged in user
            User hospitalUser = (User) session.getAttribute("user");
            if (hospitalUser == null || hospitalUser.getRole() != User.UserRole.HOSPITAL) {
                return ResponseEntity.ok(Map.of("success", false, "count", 0));
            }

            Long unreadCount = messageService.getUnreadMessageCount(hospitalUser);

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "count", unreadCount
            ));

        } catch (Exception e) {
            System.err.println("❌ Error getting unread count: " + e.getMessage());
            return ResponseEntity.ok(Map.of("success", false, "count", 0));
        }
    }

    // ==================== DONOR REGISTRATION ENDPOINTS ====================
    /**
     * Show Donor Registration Page
     */
    @GetMapping("/donor-registration")
    public String donorRegistrationPage(HttpSession session, Model model) {
        Long hospitalId = (Long) session.getAttribute("hospitalId");
        String accountType = (String) session.getAttribute("accountType");

        if (hospitalId == null || !"HOSPITAL".equals(accountType)) {
            return "redirect:/login";
        }

        Hospital hospital = hospitalRepository.findById(hospitalId).orElse(null);
        if (hospital == null) {
            return "redirect:/login";
        }

        // Get all registered donors
        List<HospitalDonor> donors = hospitalDonorRepository.findByHospitalIdAndIsActiveTrue(hospitalId);
        Long totalDonors = hospitalDonorRepository.countByHospitalIdAndIsActiveTrue(hospitalId);

        model.addAttribute("hospital", hospital);
        model.addAttribute("donors", donors);
        model.addAttribute("totalDonors", totalDonors);
        model.addAttribute("currentPage", "donor-registration");

        return "hospital/Hospital_Donor_Registration";
    }

    /**
     * Register New Donor
     */
    @PostMapping("/api/donor-register")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> registerDonor(@RequestBody Map<String, Object> donorData, HttpSession session) {
        try {
            Long hospitalId = (Long) session.getAttribute("hospitalId");
            if (hospitalId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("success", false, "message", "Hospital not logged in"));
            }

            // Create new donor
            HospitalDonor donor = new HospitalDonor();
            donor.setHospitalId(hospitalId);

            // Generate unique donor ID
            String donorId = "HD-" + hospitalId + "-" + System.currentTimeMillis();
            donor.setDonorId(donorId);

            // Personal info
            donor.setFullName((String) donorData.get("fullName"));
            donor.setPhoneNumber((String) donorData.get("phone"));
            donor.setEmail((String) donorData.get("email"));

            if (donorData.get("dateOfBirth") != null) {
                donor.setDateOfBirth(java.time.LocalDate.parse((String) donorData.get("dateOfBirth")));
            }

            // Blood & Location
            donor.setBloodGroup((String) donorData.get("bloodGroup"));
            donor.setDistrict((String) donorData.get("district"));
            donor.setThana((String) donorData.get("thana"));
            donor.setAddress((String) donorData.get("address"));
            donor.setPreferredDonationArea((String) donorData.get("preferredArea"));

            // Donation history
            if (donorData.get("lastDonationDate") != null && !((String) donorData.get("lastDonationDate")).isEmpty()) {
                donor.setLastDonationDate(java.time.LocalDate.parse((String) donorData.get("lastDonationDate")));
            }

            // Health info
            if (donorData.get("weight") != null) {
                donor.setWeight(Integer.parseInt(donorData.get("weight").toString()));
            }
            donor.setHealthConditions((String) donorData.get("healthConditions"));

            // Availability
            donor.setAvailabilityStatus((String) donorData.get("availabilityStatus"));
            if (donorData.get("availableDate") != null && !((String) donorData.get("availableDate")).isEmpty()) {
                donor.setAvailableFromDate(java.time.LocalDate.parse((String) donorData.get("availableDate")));
            }

            // Documents & Endorsement
            donor.setNidFilePath((String) donorData.get("nidPath"));
            donor.setHealthCertificatePath((String) donorData.get("healthCertPath"));
            donor.setDonationCertificatePath((String) donorData.get("donationCertPath"));
            donor.setEndorsement((String) donorData.get("endorsement"));

            // Save donor
            HospitalDonor savedDonor = hospitalDonorRepository.save(donor);

            // ✅ AUTO UPDATE BLOOD INVENTORY - Add 1 unit when donor registers
            try {
                String bloodGroup = donor.getBloodGroup();
                BloodInventory inventory = bloodInventoryRepository
                        .findByHospitalIdAndBloodGroup(hospitalId, bloodGroup)
                        .orElseGet(() -> {
                            // Create new inventory entry if doesn't exist
                            BloodInventory newInventory = new BloodInventory();
                            newInventory.setHospitalId(hospitalId);
                            newInventory.setBloodGroup(bloodGroup);
                            newInventory.setUnitsAvailable(0);
                            newInventory.setUnitsReserved(0);
                            newInventory.setMinimumRequired(10);
                            newInventory.setExpiryWithinWeek(0);
                            newInventory.setExpiryWithinMonth(0);
                            return newInventory;
                        });

                // Increment available units by 1
                inventory.setUnitsAvailable(inventory.getUnitsAvailable() + 1);
                bloodInventoryRepository.save(inventory);

                System.out.println("✅ Blood inventory updated: " + bloodGroup + " - New count: " + inventory.getUnitsAvailable());
            } catch (Exception e) {
                System.err.println("⚠️ Warning: Failed to update blood inventory: " + e.getMessage());
                // Don't fail donor registration if inventory update fails
            }

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Donor registered successfully and inventory updated",
                    "donorId", savedDonor.getDonorId(),
                    "donor", savedDonor
            ));

        } catch (Exception e) {
            System.err.println("❌ Error registering donor: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "Failed to register donor: " + e.getMessage()));
        }
    }

    /**
     * Get All Donors for Hospital
     */
    @GetMapping("/api/donors")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getAllDonors(HttpSession session) {
        try {
            Long hospitalId = (Long) session.getAttribute("hospitalId");
            if (hospitalId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("success", false, "message", "Hospital not logged in"));
            }

            List<HospitalDonor> donors = hospitalDonorRepository.findByHospitalIdAndIsActiveTrue(hospitalId);

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "donors", donors,
                    "total", donors.size()
            ));

        } catch (Exception e) {
            System.err.println("❌ Error fetching donors: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "Failed to fetch donors"));
        }
    }

    /**
     * Get Single Donor Details
     */
    @GetMapping("/api/donor/{id}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getDonor(@PathVariable Long id, HttpSession session) {
        try {
            Long hospitalId = (Long) session.getAttribute("hospitalId");
            if (hospitalId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("success", false, "message", "Hospital not logged in"));
            }

            HospitalDonor donor = hospitalDonorRepository.findById(id).orElse(null);

            if (donor == null || !donor.getHospitalId().equals(hospitalId)) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("success", false, "message", "Donor not found"));
            }

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "donor", donor
            ));

        } catch (Exception e) {
            System.err.println("❌ Error fetching donor: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "Failed to fetch donor"));
        }
    }

    /**
     * Update Donor
     */
    @PutMapping("/api/donor/{id}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> updateDonor(@PathVariable Long id, @RequestBody Map<String, Object> donorData, HttpSession session) {
        try {
            Long hospitalId = (Long) session.getAttribute("hospitalId");
            if (hospitalId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("success", false, "message", "Hospital not logged in"));
            }

            HospitalDonor donor = hospitalDonorRepository.findById(id).orElse(null);

            if (donor == null || !donor.getHospitalId().equals(hospitalId)) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("success", false, "message", "Donor not found"));
            }

            // Update fields
            if (donorData.containsKey("fullName")) {
                donor.setFullName((String) donorData.get("fullName"));
            }
            if (donorData.containsKey("phone")) {
                donor.setPhoneNumber((String) donorData.get("phone"));
            }
            if (donorData.containsKey("email")) {
                donor.setEmail((String) donorData.get("email"));
            }
            if (donorData.containsKey("bloodGroup")) {
                donor.setBloodGroup((String) donorData.get("bloodGroup"));
            }
            if (donorData.containsKey("district")) {
                donor.setDistrict((String) donorData.get("district"));
            }
            if (donorData.containsKey("thana")) {
                donor.setThana((String) donorData.get("thana"));
            }
            if (donorData.containsKey("address")) {
                donor.setAddress((String) donorData.get("address"));
            }
            if (donorData.containsKey("availabilityStatus")) {
                donor.setAvailabilityStatus((String) donorData.get("availabilityStatus"));
            }

            HospitalDonor updatedDonor = hospitalDonorRepository.save(donor);

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Donor updated successfully",
                    "donor", updatedDonor
            ));

        } catch (Exception e) {
            System.err.println("❌ Error updating donor: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "Failed to update donor"));
        }
    }

    /**
     * Delete Donor (Soft Delete)
     */
    @DeleteMapping("/api/donor/{id}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> deleteDonor(@PathVariable Long id, HttpSession session) {
        try {
            Long hospitalId = (Long) session.getAttribute("hospitalId");
            if (hospitalId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("success", false, "message", "Hospital not logged in"));
            }

            HospitalDonor donor = hospitalDonorRepository.findById(id).orElse(null);

            if (donor == null || !donor.getHospitalId().equals(hospitalId)) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("success", false, "message", "Donor not found"));
            }

            // Soft delete
            donor.setIsActive(false);
            hospitalDonorRepository.save(donor);

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Donor deleted successfully"
            ));

        } catch (Exception e) {
            System.err.println("❌ Error deleting donor: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "Failed to delete donor"));
        }
    }

    /**
     * Search Donors
     */
    @GetMapping("/api/donors/search")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> searchDonors(
            @org.springframework.web.bind.annotation.RequestParam(required = false) String keyword,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String bloodGroup,
            HttpSession session) {
        try {
            Long hospitalId = (Long) session.getAttribute("hospitalId");
            if (hospitalId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("success", false, "message", "Hospital not logged in"));
            }

            List<HospitalDonor> donors;

            if (keyword != null && !keyword.isEmpty()) {
                donors = hospitalDonorRepository.searchDonors(hospitalId, keyword);
            } else if (bloodGroup != null && !bloodGroup.isEmpty()) {
                donors = hospitalDonorRepository.findByHospitalIdAndBloodGroupAndIsActiveTrue(hospitalId, bloodGroup);
            } else {
                donors = hospitalDonorRepository.findByHospitalIdAndIsActiveTrue(hospitalId);
            }

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "donors", donors,
                    "total", donors.size()
            ));

        } catch (Exception e) {
            System.err.println("❌ Error searching donors: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "Failed to search donors"));
        }
    }

    // ==================== BLOOD REQUEST ENDPOINTS ====================
    /**
     * Show Find Blood/Donor Page
     */
    @GetMapping("/find-blood")
    public String findBloodPage(HttpSession session, Model model) {
        Long hospitalId = (Long) session.getAttribute("hospitalId");
        String accountType = (String) session.getAttribute("accountType");

        if (hospitalId == null || !"HOSPITAL".equals(accountType)) {
            return "redirect:/login";
        }

        Hospital hospital = hospitalRepository.findById(hospitalId).orElse(null);
        if (hospital == null) {
            return "redirect:/login";
        }

        model.addAttribute("hospital", hospital);
        model.addAttribute("currentPage", "find-blood");

        return "hospital/find-blood";
    }

    /**
     * Search Donors API (Both System Users and Hospital Donors)
     */
    @GetMapping("/api/search-donors")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> searchDonors(
            HttpSession session,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String source,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String bloodGroup,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String location,
            @org.springframework.web.bind.annotation.RequestParam(required = false) Boolean availableOnly) {
        try {
            Long hospitalId = (Long) session.getAttribute("hospitalId");

            List<Map<String, Object>> donors = new ArrayList<>();

            // Search System Users (who registered as donors)
            if ("users".equals(source) || "all".equals(source) || source == null) {
                List<User> userDonors = userRepository.findAll().stream()
                        .filter(user -> user.getBloodGroup() != null && !user.getBloodGroup().trim().isEmpty())
                        .filter(user -> bloodGroup == null || bloodGroup.equals("ALL") || bloodGroup.equals(user.getBloodGroup()))
                        .filter(user -> location == null || location.trim().isEmpty()
                        || (user.getAddress() != null && user.getAddress().toLowerCase().contains(location.toLowerCase())))
                        .collect(Collectors.toList());

                for (User user : userDonors) {
                    Map<String, Object> donorMap = new HashMap<>();
                    donorMap.put("id", user.getId());
                    donorMap.put("name", user.getFirstName() + " " + user.getLastName());
                    donorMap.put("bloodGroup", user.getBloodGroup());
                    donorMap.put("gender", user.getGender());
                    donorMap.put("phone", user.getPhone());
                    donorMap.put("email", user.getEmail());
                    donorMap.put("address", user.getAddress());
                    donorMap.put("profilePhoto", user.getProfilePhotoUrl());
                    donorMap.put("source", "USER");
                    donorMap.put("verified", true); // System users are verified
                    donorMap.put("availableToDonate", true); // Assume available
                    donors.add(donorMap);
                }
            }

            // Search Hospital's Own Donors
            if ("hospital".equals(source) || "all".equals(source) || source == null) {
                List<HospitalDonor> hospitalDonors = hospitalDonorRepository.findAll().stream()
                        .filter(donor -> donor.getHospitalId() != null && donor.getHospitalId().equals(hospitalId))
                        .filter(donor -> bloodGroup == null || bloodGroup.equals("ALL") || bloodGroup.equals(donor.getBloodGroup()))
                        .filter(donor -> location == null || location.trim().isEmpty()
                        || (donor.getAddress() != null && donor.getAddress().toLowerCase().contains(location.toLowerCase()))
                        || (donor.getDistrict() != null && donor.getDistrict().toLowerCase().contains(location.toLowerCase()))
                        || (donor.getThana() != null && donor.getThana().toLowerCase().contains(location.toLowerCase())))
                        .filter(donor -> !Boolean.TRUE.equals(availableOnly) || "available".equalsIgnoreCase(donor.getAvailabilityStatus()))
                        .collect(Collectors.toList());

                for (HospitalDonor donor : hospitalDonors) {
                    Map<String, Object> donorMap = new HashMap<>();
                    donorMap.put("id", donor.getId());
                    donorMap.put("name", donor.getFullName());
                    donorMap.put("bloodGroup", donor.getBloodGroup());
                    donorMap.put("phone", donor.getPhoneNumber());
                    donorMap.put("email", donor.getEmail());
                    donorMap.put("address", donor.getAddress());
                    donorMap.put("district", donor.getDistrict());
                    donorMap.put("thana", donor.getThana());
                    donorMap.put("weight", donor.getWeight());
                    donorMap.put("lastDonationDate", donor.getLastDonationDate() != null ? donor.getLastDonationDate().toString() : null);
                    donorMap.put("totalDonations", donor.getTotalDonations());
                    donorMap.put("availabilityStatus", donor.getAvailabilityStatus());
                    donorMap.put("source", "HOSPITAL");
                    donorMap.put("verified", donor.getIsVerified());
                    donorMap.put("availableToDonate", "available".equalsIgnoreCase(donor.getAvailabilityStatus()));
                    donorMap.put("nidFile", donor.getNidFilePath());
                    donorMap.put("healthCertificate", donor.getHealthCertificatePath());
                    donors.add(donorMap);
                }
            }

            // Sort by availability and verification
            donors.sort((d1, d2) -> {
                boolean available1 = (Boolean) d1.get("availableToDonate");
                boolean available2 = (Boolean) d2.get("availableToDonate");
                if (available1 != available2) {
                    return available2 ? 1 : -1;
                }

                boolean verified1 = (Boolean) d1.get("verified");
                boolean verified2 = (Boolean) d2.get("verified");
                return verified2 ? 1 : -1;
            });

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "donors", donors,
                    "total", donors.size()
            ));

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "Failed to search donors: " + e.getMessage()));
        }
    }

    /**
     * Show Blood Requests Page (All requests + Create new)
     */
    @GetMapping("/blood-requests")
    public String bloodRequestsPage(HttpSession session, Model model) {
        Long hospitalId = (Long) session.getAttribute("hospitalId");
        String accountType = (String) session.getAttribute("accountType");

        if (hospitalId == null || !"HOSPITAL".equals(accountType)) {
            return "redirect:/login";
        }

        Hospital hospital = hospitalRepository.findById(hospitalId).orElse(null);
        if (hospital == null) {
            return "redirect:/login";
        }

        model.addAttribute("hospital", hospital);
        model.addAttribute("currentPage", "blood-requests");

        return "hospital/blood-requests";
    }

    /**
     * Show Make Blood Request Page
     */
    @GetMapping("/make-blood-request")
    public String makeBloodRequestPage(HttpSession session, Model model) {
        Long hospitalId = (Long) session.getAttribute("hospitalId");
        String accountType = (String) session.getAttribute("accountType");

        if (hospitalId == null || !"HOSPITAL".equals(accountType)) {
            return "redirect:/login";
        }

        Hospital hospital = hospitalRepository.findById(hospitalId).orElse(null);
        if (hospital == null) {
            return "redirect:/login";
        }

        model.addAttribute("hospital", hospital);
        model.addAttribute("currentPage", "make-blood-request");

        return "hospital/Hospital_Make_Blood_Request";
    }

    /**
     * Get All Blood Requests with Filters
     */
    @GetMapping("/api/blood-requests")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getAllBloodRequests(
            HttpSession session,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String bloodGroup,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String status,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String urgency,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String location,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String createdBy) {
        try {
            Long hospitalId = (Long) session.getAttribute("hospitalId");

            // Get all blood requests
            List<BloodRequest> allRequests = bloodRequestRepository.findAll();

            // Apply filters
            List<BloodRequest> filteredRequests = allRequests.stream()
                    .filter(request -> bloodGroup == null || bloodGroup.equals("ALL") || bloodGroup.equals(request.getBloodGroup()))
                    .filter(request -> status == null || status.equals("ALL") || status.equals(request.getStatus().toString()))
                    .filter(request -> urgency == null || urgency.equals("ALL")
                    || (urgency.equals("URGENT") && request.getIsUrgent())
                    || (urgency.equals("NORMAL") && !request.getIsUrgent()))
                    .filter(request -> location == null || location.trim().isEmpty()
                    || (request.getLocation() != null && request.getLocation().toLowerCase().contains(location.toLowerCase()))
                    || (request.getCity() != null && request.getCity().toLowerCase().contains(location.toLowerCase())))
                    .filter(request -> {
                        if (createdBy == null || createdBy.equals("ALL")) {
                            return true;
                        }
                        if (createdBy.equals("MY_REQUESTS")) {
                            return request.getHospital() != null && request.getHospital().getId().equals(hospitalId);
                        }
                        if (createdBy.equals("USER")) {
                            return request.getUser() != null;
                        }
                        if (createdBy.equals("HOSPITAL")) {
                            return request.getHospital() != null;
                        }
                        if (createdBy.equals("ORGANIZATION")) {
                            return request.getOrganization() != null;
                        }
                        return true;
                    })
                    .sorted((r1, r2) -> r2.getCreatedAt().compareTo(r1.getCreatedAt()))
                    .collect(Collectors.toList());

            // Convert to response format
            List<Map<String, Object>> requestList = filteredRequests.stream().map(request -> {
                Map<String, Object> requestMap = new HashMap<>();
                requestMap.put("id", request.getId());
                requestMap.put("patientName", request.getPatientName());
                requestMap.put("patientAge", request.getPatientAge());
                requestMap.put("patientGender", request.getPatientGender());
                requestMap.put("bloodGroup", request.getBloodGroup());
                requestMap.put("unitsRequired", request.getUnitsRequired());
                requestMap.put("isUrgent", request.getIsUrgent());
                requestMap.put("status", request.getStatus().toString());
                requestMap.put("contactNumber", request.getContactNumber());
                requestMap.put("email", request.getEmail());
                requestMap.put("location", request.getLocation());
                requestMap.put("city", request.getCity());
                requestMap.put("area", request.getArea());
                requestMap.put("requiredDate", request.getRequiredDate() != null ? request.getRequiredDate().toString() : null);
                requestMap.put("requiredTime", request.getRequiredTime() != null ? request.getRequiredTime().toString() : null);
                requestMap.put("reason", request.getReason());
                requestMap.put("createdAt", request.getCreatedAt().toString());
                requestMap.put("privacy", request.getPrivacy());

                // Creator information
                if (request.getUser() != null) {
                    requestMap.put("creatorType", "USER");
                    requestMap.put("creatorName", request.getUser().getFirstName() + " " + request.getUser().getLastName());
                } else if (request.getHospital() != null) {
                    requestMap.put("creatorType", "HOSPITAL");
                    requestMap.put("creatorName", request.getHospital().getHospitalName());
                    requestMap.put("hospitalAddress", request.getHospitalAddress());
                    requestMap.put("isMyRequest", request.getHospital().getId().equals(hospitalId));
                } else if (request.getOrganization() != null) {
                    requestMap.put("creatorType", "ORGANIZATION");
                    requestMap.put("creatorName", request.getOrganization().getOrganizationName());
                }

                return requestMap;
            }).collect(Collectors.toList());

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "requests", requestList,
                    "total", requestList.size()
            ));

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "Failed to fetch blood requests"));
        }
    }

    /**
     * Create Blood Request
     */
    @PostMapping("/api/blood-request/create")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> createBloodRequest(@RequestBody Map<String, Object> requestData,
            HttpSession session) {
        try {
            Long hospitalId = (Long) session.getAttribute("hospitalId");
            String accountType = (String) session.getAttribute("accountType");

            if (hospitalId == null || !"HOSPITAL".equals(accountType)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("success", false, "message", "Unauthorized access"));
            }

            Hospital hospital = hospitalRepository.findById(hospitalId).orElse(null);
            if (hospital == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("success", false, "message", "Hospital not found"));
            }

            // Create new blood request
            BloodRequest bloodRequest = new BloodRequest();

            // Patient Information
            bloodRequest.setPatientName((String) requestData.get("patientName"));
            bloodRequest.setPatientAge(Integer.parseInt(requestData.get("patientAge").toString()));
            bloodRequest.setPatientGender((String) requestData.get("patientGender"));

            // Contact Information
            bloodRequest.setContactNumber((String) requestData.get("contactNumber"));
            bloodRequest.setEmail((String) requestData.get("email"));

            // Blood Requirement
            bloodRequest.setBloodGroup((String) requestData.get("bloodGroup"));
            bloodRequest.setUnitsRequired(Integer.parseInt(requestData.get("unitsRequired").toString()));

            // Date and Time
            bloodRequest.setRequiredDate(LocalDate.parse((String) requestData.get("requiredDate")));
            bloodRequest.setNeededDate(LocalDate.parse((String) requestData.get("neededDate")));

            String timeStr = (String) requestData.get("requiredTime");
            if (timeStr != null && !timeStr.isEmpty()) {
                bloodRequest.setRequiredTime(timeStr);
            }

            // Reason and Urgency
            bloodRequest.setReason((String) requestData.get("reason"));
            bloodRequest.setIsUrgent(Boolean.parseBoolean(requestData.get("isUrgent").toString()));

            // Hospital and Location
            bloodRequest.setHospitalName((String) requestData.get("hospitalName"));
            bloodRequest.setHospitalAddress((String) requestData.get("hospitalAddress"));
            bloodRequest.setLocation((String) requestData.get("location"));
            bloodRequest.setCity((String) requestData.get("city"));
            bloodRequest.setArea((String) requestData.get("area"));

            // Privacy and Status
            bloodRequest.setPrivacy((String) requestData.get("privacy"));
            bloodRequest.setStatus(RequestStatus.PENDING);

            // Set hospital relationship
            bloodRequest.setHospital(hospital);

            // Save blood request
            BloodRequest savedRequest = bloodRequestRepository.save(bloodRequest);

            System.out.println("✅ Blood request created successfully by Hospital: " + hospital.getHospitalName());
            System.out.println("   Patient: " + savedRequest.getPatientName());
            System.out.println("   Blood Group: " + savedRequest.getBloodGroup());
            System.out.println("   Units Required: " + savedRequest.getUnitsRequired());

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Blood request created successfully",
                    "requestId", savedRequest.getId()
            ));

        } catch (Exception e) {
            System.err.println("❌ Error creating blood request: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "Failed to create blood request: " + e.getMessage()));
        }
    }

    // ==================== DONATION HISTORY SECTION ====================
    /**
     * Show Donation History Page
     */
    @GetMapping("/donation-history")
    public String donationHistoryPage(HttpSession session, Model model) {
        Long hospitalId = (Long) session.getAttribute("hospitalId");
        String accountType = (String) session.getAttribute("accountType");

        if (hospitalId == null || !"HOSPITAL".equals(accountType)) {
            return "redirect:/login";
        }

        com.LifeSaverBD.BMS.entity.Hospital hospital = hospitalRepository.findById(hospitalId).orElse(null);
        if (hospital == null) {
            return "redirect:/login";
        }

        model.addAttribute("hospital", hospital);
        model.addAttribute("currentPage", "donation-history");

        return "hospital/donation-history";
    }

    /**
     * Get All Donation History (with filters)
     */
    @GetMapping("/api/donation-history")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getDonationHistory(
            HttpSession session,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String bloodGroup,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String startDate,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String endDate,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String status,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String donorType,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String search
    ) {
        try {
            Long hospitalId = (Long) session.getAttribute("hospitalId");
            if (hospitalId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("success", false, "message", "Unauthorized"));
            }

            List<com.LifeSaverBD.BMS.entity.DonationHistory> donations;

            // Search by donor name or phone
            if (search != null && !search.trim().isEmpty()) {
                donations = donationHistoryRepository.searchDonations(hospitalId, search);
            } // Filter by multiple criteria
            else {
                LocalDate start = (startDate != null && !startDate.isEmpty())
                        ? LocalDate.parse(startDate) : null;
                LocalDate end = (endDate != null && !endDate.isEmpty())
                        ? LocalDate.parse(endDate) : null;

                donations = donationHistoryRepository.filterDonations(
                        hospitalId,
                        (bloodGroup != null && !bloodGroup.isEmpty()) ? bloodGroup : null,
                        start,
                        end,
                        (status != null && !status.isEmpty()) ? status : null,
                        (donorType != null && !donorType.isEmpty()) ? donorType : null
                );
            }

            // Get statistics
            Long totalDonations = donationHistoryRepository.countByHospitalId(hospitalId);
            Long thisMonthCount = donationHistoryRepository.countThisMonth(hospitalId);
            Long thisYearCount = donationHistoryRepository.countThisYear(hospitalId);
            Long totalUnits = donationHistoryRepository.sumUnitsCollected(hospitalId);

            // Convert to response format
            List<Map<String, Object>> donationsList = donations.stream()
                    .map(d -> {
                        Map<String, Object> map = new HashMap<>();
                        map.put("id", d.getId());
                        map.put("donorName", d.getDonorName());
                        map.put("donorPhone", d.getDonorPhone());
                        map.put("donorBloodGroup", d.getDonorBloodGroup());
                        map.put("donorType", d.getDonorType());
                        map.put("donorAge", d.getDonorAge());
                        map.put("donorGender", d.getDonorGender());
                        map.put("donationDate", d.getDonationDate() != null ? d.getDonationDate().toString() : null);
                        map.put("donationTime", d.getDonationTime());
                        map.put("unitsCollected", d.getUnitsCollected());
                        map.put("bloodComponent", d.getBloodComponent());
                        map.put("hemoglobinLevel", d.getHemoglobinLevel());
                        map.put("bloodPressure", d.getBloodPressure());
                        map.put("weightKg", d.getWeightKg());
                        map.put("patientName", d.getPatientName());
                        map.put("purpose", d.getPurpose());
                        map.put("collectedBy", d.getCollectedBy());
                        map.put("processingStatus", d.getProcessingStatus());
                        map.put("storageLocation", d.getStorageLocation());
                        map.put("nextEligibleDate", d.getNextEligibleDate() != null ? d.getNextEligibleDate().toString() : null);
                        map.put("adverseReaction", d.getAdverseReaction());
                        map.put("remarks", d.getRemarks());
                        map.put("createdAt", d.getCreatedAt() != null ? d.getCreatedAt().toString() : null);
                        return map;
                    })
                    .collect(Collectors.toList());

            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("donations", donationsList);
            response.put("statistics", Map.of(
                    "total", totalDonations != null ? totalDonations : 0,
                    "thisMonth", thisMonthCount != null ? thisMonthCount : 0,
                    "thisYear", thisYearCount != null ? thisYearCount : 0,
                    "totalUnits", totalUnits != null ? totalUnits : 0
            ));

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            System.err.println("❌ Error fetching donation history: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "Error fetching donation history"));
        }
    }

    /**
     * Create New Donation Record
     */
    @PostMapping("/api/donation-history")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> createDonationRecord(
            HttpSession session,
            @RequestBody Map<String, Object> donationData
    ) {
        try {
            Long hospitalId = (Long) session.getAttribute("hospitalId");
            if (hospitalId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("success", false, "message", "Unauthorized"));
            }

            com.LifeSaverBD.BMS.entity.Hospital hospital = hospitalRepository.findById(hospitalId).orElse(null);
            if (hospital == null) {
                return ResponseEntity.badRequest()
                        .body(Map.of("success", false, "message", "Hospital not found"));
            }

            com.LifeSaverBD.BMS.entity.DonationHistory donation = new com.LifeSaverBD.BMS.entity.DonationHistory();

            // Hospital & Donor Info
            donation.setHospitalId(hospitalId);
            donation.setDonorType(donationData.get("donorType").toString());

            if (donationData.get("donorId") != null) {
                donation.setDonorId(Long.parseLong(donationData.get("donorId").toString()));
            }

            donation.setDonorName(donationData.get("donorName").toString());
            donation.setDonorPhone(donationData.get("donorPhone").toString());
            donation.setDonorBloodGroup(donationData.get("donorBloodGroup").toString());

            if (donationData.get("donorAge") != null) {
                donation.setDonorAge(Integer.parseInt(donationData.get("donorAge").toString()));
            }
            if (donationData.get("donorGender") != null) {
                donation.setDonorGender(donationData.get("donorGender").toString());
            }

            // Donation Details
            donation.setDonationDate(LocalDate.parse(donationData.get("donationDate").toString()));
            donation.setDonationTime(donationData.get("donationTime").toString());
            donation.setUnitsCollected(Integer.parseInt(donationData.get("unitsCollected").toString()));

            if (donationData.get("bloodComponent") != null) {
                donation.setBloodComponent(donationData.get("bloodComponent").toString());
            }

            // Medical Tests
            if (donationData.get("hemoglobinLevel") != null) {
                donation.setHemoglobinLevel(donationData.get("hemoglobinLevel").toString());
            }
            if (donationData.get("bloodPressure") != null) {
                donation.setBloodPressure(donationData.get("bloodPressure").toString());
            }
            if (donationData.get("weightKg") != null) {
                donation.setWeightKg(Integer.parseInt(donationData.get("weightKg").toString()));
            }
            if (donationData.get("temperature") != null) {
                donation.setTemperature(donationData.get("temperature").toString());
            }
            if (donationData.get("medicalNotes") != null) {
                donation.setMedicalNotes(donationData.get("medicalNotes").toString());
            }

            // Purpose & Association
            if (donationData.get("bloodRequestId") != null) {
                donation.setBloodRequestId(Long.parseLong(donationData.get("bloodRequestId").toString()));
            }
            if (donationData.get("patientName") != null) {
                donation.setPatientName(donationData.get("patientName").toString());
            }
            if (donationData.get("purpose") != null) {
                donation.setPurpose(donationData.get("purpose").toString());
            }

            // Staff Info
            if (donationData.get("collectedBy") != null) {
                donation.setCollectedBy(donationData.get("collectedBy").toString());
            }
            if (donationData.get("staffDesignation") != null) {
                donation.setStaffDesignation(donationData.get("staffDesignation").toString());
            }
            if (donationData.get("processingStatus") != null) {
                donation.setProcessingStatus(donationData.get("processingStatus").toString());
            }
            if (donationData.get("storageLocation") != null) {
                donation.setStorageLocation(donationData.get("storageLocation").toString());
            }

            // Calculate next eligible date (3 months for male, 4 months for female)
            String gender = donation.getDonorGender();
            int monthsToAdd = (gender != null && gender.equalsIgnoreCase("female")) ? 4 : 3;
            donation.setNextEligibleDate(donation.getDonationDate().plusMonths(monthsToAdd));

            // Additional Info
            if (donationData.get("adverseReaction") != null) {
                donation.setAdverseReaction(donationData.get("adverseReaction").toString());
            }
            if (donationData.get("remarks") != null) {
                donation.setRemarks(donationData.get("remarks").toString());
            }

            donation.setCreatedBy(hospital.getHospitalName());

            // Save
            com.LifeSaverBD.BMS.entity.DonationHistory saved = donationHistoryRepository.save(donation);

            System.out.println("✅ Donation record created successfully");
            System.out.println("   Donor: " + saved.getDonorName());
            System.out.println("   Blood Group: " + saved.getDonorBloodGroup());
            System.out.println("   Units: " + saved.getUnitsCollected());

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Donation record created successfully",
                    "donationId", saved.getId()
            ));

        } catch (Exception e) {
            System.err.println("❌ Error creating donation record: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "Failed to create donation record"));
        }
    }

    /**
     * Get Single Donation Record Details
     */
    @GetMapping("/api/donation-history/{id}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getDonationDetails(
            HttpSession session,
            @PathVariable Long id
    ) {
        try {
            Long hospitalId = (Long) session.getAttribute("hospitalId");
            if (hospitalId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("success", false, "message", "Unauthorized"));
            }

            com.LifeSaverBD.BMS.entity.DonationHistory donation = donationHistoryRepository.findById(id).orElse(null);

            if (donation == null || !donation.getHospitalId().equals(hospitalId)) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("success", false, "message", "Donation record not found"));
            }

            Map<String, Object> donationMap = new HashMap<>();
            donationMap.put("id", donation.getId());
            donationMap.put("hospitalId", donation.getHospitalId());
            donationMap.put("donorType", donation.getDonorType());
            donationMap.put("donorId", donation.getDonorId());
            donationMap.put("donorName", donation.getDonorName());
            donationMap.put("donorPhone", donation.getDonorPhone());
            donationMap.put("donorBloodGroup", donation.getDonorBloodGroup());
            donationMap.put("donorAge", donation.getDonorAge());
            donationMap.put("donorGender", donation.getDonorGender());
            donationMap.put("donationDate", donation.getDonationDate() != null ? donation.getDonationDate().toString() : null);
            donationMap.put("donationTime", donation.getDonationTime());
            donationMap.put("unitsCollected", donation.getUnitsCollected());
            donationMap.put("bloodComponent", donation.getBloodComponent());
            donationMap.put("hemoglobinLevel", donation.getHemoglobinLevel());
            donationMap.put("bloodPressure", donation.getBloodPressure());
            donationMap.put("weightKg", donation.getWeightKg());
            donationMap.put("temperature", donation.getTemperature());
            donationMap.put("medicalNotes", donation.getMedicalNotes());
            donationMap.put("bloodRequestId", donation.getBloodRequestId());
            donationMap.put("patientName", donation.getPatientName());
            donationMap.put("purpose", donation.getPurpose());
            donationMap.put("collectedBy", donation.getCollectedBy());
            donationMap.put("staffDesignation", donation.getStaffDesignation());
            donationMap.put("processingStatus", donation.getProcessingStatus());
            donationMap.put("storageLocation", donation.getStorageLocation());
            donationMap.put("nextEligibleDate", donation.getNextEligibleDate() != null ? donation.getNextEligibleDate().toString() : null);
            donationMap.put("adverseReaction", donation.getAdverseReaction());
            donationMap.put("donorFeedback", donation.getDonorFeedback());
            donationMap.put("remarks", donation.getRemarks());
            donationMap.put("createdAt", donation.getCreatedAt() != null ? donation.getCreatedAt().toString() : null);
            donationMap.put("updatedAt", donation.getUpdatedAt() != null ? donation.getUpdatedAt().toString() : null);
            donationMap.put("createdBy", donation.getCreatedBy());

            return ResponseEntity.ok(Map.of("success", true, "donation", donationMap));

        } catch (Exception e) {
            System.err.println("❌ Error fetching donation details: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "Error fetching donation details"));
        }
    }

    /**
     * Update Donation Record
     */
    @PutMapping("/api/donation-history/{id}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> updateDonationRecord(
            HttpSession session,
            @PathVariable Long id,
            @RequestBody Map<String, Object> updateData
    ) {
        try {
            Long hospitalId = (Long) session.getAttribute("hospitalId");
            if (hospitalId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("success", false, "message", "Unauthorized"));
            }

            com.LifeSaverBD.BMS.entity.DonationHistory donation = donationHistoryRepository.findById(id).orElse(null);

            if (donation == null || !donation.getHospitalId().equals(hospitalId)) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("success", false, "message", "Donation record not found"));
            }

            // Update fields if provided
            if (updateData.containsKey("processingStatus")) {
                donation.setProcessingStatus(updateData.get("processingStatus").toString());
            }
            if (updateData.containsKey("storageLocation")) {
                donation.setStorageLocation(updateData.get("storageLocation").toString());
            }
            if (updateData.containsKey("medicalNotes")) {
                donation.setMedicalNotes(updateData.get("medicalNotes").toString());
            }
            if (updateData.containsKey("adverseReaction")) {
                donation.setAdverseReaction(updateData.get("adverseReaction").toString());
            }
            if (updateData.containsKey("donorFeedback")) {
                donation.setDonorFeedback(updateData.get("donorFeedback").toString());
            }
            if (updateData.containsKey("remarks")) {
                donation.setRemarks(updateData.get("remarks").toString());
            }

            donationHistoryRepository.save(donation);

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Donation record updated successfully"
            ));

        } catch (Exception e) {
            System.err.println("❌ Error updating donation record: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "Failed to update donation record"));
        }
    }

    /**
     * Delete Donation Record
     */
    @DeleteMapping("/api/donation-history/{id}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> deleteDonationRecord(
            HttpSession session,
            @PathVariable Long id
    ) {
        try {
            Long hospitalId = (Long) session.getAttribute("hospitalId");
            if (hospitalId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("success", false, "message", "Unauthorized"));
            }

            com.LifeSaverBD.BMS.entity.DonationHistory donation = donationHistoryRepository.findById(id).orElse(null);

            if (donation == null || !donation.getHospitalId().equals(hospitalId)) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("success", false, "message", "Donation record not found"));
            }

            donationHistoryRepository.deleteById(id);

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Donation record deleted successfully"
            ));

        } catch (Exception e) {
            System.err.println("❌ Error deleting donation record: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "Failed to delete donation record"));
        }
    }

    // ==================== DONOR LEADERBOARD SECTION ====================
    /**
     * Get Blood Inventory Data (API)
     */
    @GetMapping("/api/inventory")
    @ResponseBody
    public Map<String, Object> getInventoryData(HttpSession session) {
        Map<String, Object> response = new HashMap<>();

        try {
            User loggedInUser = (User) session.getAttribute("user");
            if (loggedInUser == null) {
                response.put("success", false);
                response.put("message", "User not logged in");
                return response;
            }

            // Find hospital by user
            Hospital hospital = hospitalRepository.findByUser(loggedInUser)
                    .orElseGet(() -> hospitalRepository.findByHospitalEmail(loggedInUser.getEmail())
                    .orElse(null));

            if (hospital == null) {
                response.put("success", false);
                response.put("message", "Hospital not found");
                return response;
            }

            Long hospitalId = hospital.getId();

            // Get or initialize inventory for all blood groups
            String[] bloodGroups = {"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"};
            List<BloodInventory> inventoryList = new ArrayList<>();

            for (String bloodGroup : bloodGroups) {
                BloodInventory inventory = bloodInventoryRepository
                        .findByHospitalIdAndBloodGroup(hospitalId, bloodGroup)
                        .orElseGet(() -> {
                            BloodInventory newInventory = new BloodInventory();
                            newInventory.setHospitalId(hospitalId);
                            newInventory.setBloodGroup(bloodGroup);
                            newInventory.setUnitsAvailable(0);
                            newInventory.setUnitsReserved(0);
                            newInventory.setMinimumRequired(10);
                            newInventory.setExpiryWithinWeek(0);
                            newInventory.setExpiryWithinMonth(0);
                            return bloodInventoryRepository.save(newInventory);
                        });
                inventoryList.add(inventory);
            }

            // Calculate statistics
            Integer totalUnits = bloodInventoryRepository.getTotalUnitsAvailableByHospitalId(hospitalId);
            Integer reservedUnits = bloodInventoryRepository.getTotalUnitsReservedByHospitalId(hospitalId);
            Long lowStockCount = bloodInventoryRepository.countLowStockByHospitalId(hospitalId);
            Integer expiringUnits = bloodInventoryRepository.getTotalExpiringWithinWeekByHospitalId(hospitalId);

            response.put("success", true);
            response.put("inventory", inventoryList);
            response.put("statistics", Map.of(
                    "totalUnits", totalUnits != null ? totalUnits : 0,
                    "reservedUnits", reservedUnits != null ? reservedUnits : 0,
                    "lowStockCount", lowStockCount != null ? lowStockCount : 0,
                    "expiringUnits", expiringUnits != null ? expiringUnits : 0,
                    "bloodGroups", bloodGroups.length
            ));

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error fetching inventory: " + e.getMessage());
        }

        return response;
    }

    /**
     * Update Blood Inventory (API)
     */
    @PostMapping("/api/inventory/update")
    @ResponseBody
    public Map<String, Object> updateInventory(@RequestBody Map<String, Object> request, HttpSession session) {
        Map<String, Object> response = new HashMap<>();

        try {
            User loggedInUser = (User) session.getAttribute("user");
            if (loggedInUser == null) {
                response.put("success", false);
                response.put("message", "User not logged in");
                return response;
            }

            Hospital hospital = hospitalRepository.findByUser(loggedInUser)
                    .orElseGet(() -> hospitalRepository.findByHospitalEmail(loggedInUser.getEmail())
                    .orElse(null));

            if (hospital == null) {
                response.put("success", false);
                response.put("message", "Hospital not found");
                return response;
            }

            Long inventoryId = Long.valueOf(request.get("id").toString());
            BloodInventory inventory = bloodInventoryRepository.findById(inventoryId)
                    .orElse(null);

            if (inventory == null || !inventory.getHospitalId().equals(hospital.getId())) {
                response.put("success", false);
                response.put("message", "Inventory not found");
                return response;
            }

            // Update fields
            if (request.containsKey("unitsAvailable")) {
                inventory.setUnitsAvailable(Integer.valueOf(request.get("unitsAvailable").toString()));
            }
            if (request.containsKey("unitsReserved")) {
                inventory.setUnitsReserved(Integer.valueOf(request.get("unitsReserved").toString()));
            }
            if (request.containsKey("minimumRequired")) {
                inventory.setMinimumRequired(Integer.valueOf(request.get("minimumRequired").toString()));
            }
            if (request.containsKey("expiryWithinWeek")) {
                inventory.setExpiryWithinWeek(Integer.valueOf(request.get("expiryWithinWeek").toString()));
            }
            if (request.containsKey("expiryWithinMonth")) {
                inventory.setExpiryWithinMonth(Integer.valueOf(request.get("expiryWithinMonth").toString()));
            }

            bloodInventoryRepository.save(inventory);

            response.put("success", true);
            response.put("message", "Inventory updated successfully");
            response.put("inventory", inventory);

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error updating inventory: " + e.getMessage());
        }

        return response;
    }

    /**
     * Sync Blood Inventory from Donor Count (Real Data)
     */
    @PostMapping("/api/inventory/sync-from-donors")
    @ResponseBody
    public Map<String, Object> syncInventoryFromDonors(HttpSession session) {
        Map<String, Object> response = new HashMap<>();

        try {
            User loggedInUser = (User) session.getAttribute("user");
            if (loggedInUser == null) {
                response.put("success", false);
                response.put("message", "User not logged in");
                return response;
            }

            Hospital hospital = hospitalRepository.findByUser(loggedInUser)
                    .orElseGet(() -> hospitalRepository.findByHospitalEmail(loggedInUser.getEmail())
                    .orElse(null));

            if (hospital == null) {
                response.put("success", false);
                response.put("message", "Hospital not found");
                return response;
            }

            Long hospitalId = hospital.getId();

            // Get all active donors for this hospital
            List<HospitalDonor> allDonors = hospitalDonorRepository.findByHospitalIdAndIsActiveTrue(hospitalId);

            // Count donors by blood group
            String[] bloodGroups = {"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"};
            Map<String, Long> donorCountByBloodGroup = new HashMap<>();

            for (String bloodGroup : bloodGroups) {
                long count = allDonors.stream()
                        .filter(donor -> bloodGroup.equals(donor.getBloodGroup()))
                        .count();
                donorCountByBloodGroup.put(bloodGroup, count);
            }

            // Update inventory based on donor count
            int updatedCount = 0;
            for (String bloodGroup : bloodGroups) {
                BloodInventory inventory = bloodInventoryRepository
                        .findByHospitalIdAndBloodGroup(hospitalId, bloodGroup)
                        .orElseGet(() -> {
                            BloodInventory newInventory = new BloodInventory();
                            newInventory.setHospitalId(hospitalId);
                            newInventory.setBloodGroup(bloodGroup);
                            newInventory.setUnitsReserved(0);
                            newInventory.setMinimumRequired(10);
                            newInventory.setExpiryWithinWeek(0);
                            newInventory.setExpiryWithinMonth(0);
                            return newInventory;
                        });

                // Set units available to actual donor count
                inventory.setUnitsAvailable(donorCountByBloodGroup.get(bloodGroup).intValue());
                bloodInventoryRepository.save(inventory);
                updatedCount++;
            }

            response.put("success", true);
            response.put("message", "Inventory synced from donor database");
            response.put("updatedGroups", updatedCount);
            response.put("totalDonors", allDonors.size());
            response.put("donorCountByBloodGroup", donorCountByBloodGroup);

        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Error syncing inventory: " + e.getMessage());
        }

        return response;
    }

    /**
     * Show Total Events Page
     */
    @GetMapping("/total-events")
    public String totalEventsPage(HttpSession session, Model model) {
        User loggedInUser = (User) session.getAttribute("user");

        if (loggedInUser == null) {
            return "redirect:/login";
        }

        if (loggedInUser.getRole() != User.UserRole.HOSPITAL) {
            return "redirect:/user/dashboard";
        }

        model.addAttribute("user", loggedInUser);
        return "hospital/total-events";
    }

    /**
     * Show Donor Leaderboard Page
     */
    @GetMapping("/donor-leaderboard")
    public String donorLeaderboardPage(HttpSession session, Model model) {
        Long hospitalId = (Long) session.getAttribute("hospitalId");
        String accountType = (String) session.getAttribute("accountType");

        if (hospitalId == null || !"HOSPITAL".equals(accountType)) {
            return "redirect:/login";
        }

        com.LifeSaverBD.BMS.entity.Hospital hospital = hospitalRepository.findById(hospitalId).orElse(null);
        if (hospital == null) {
            return "redirect:/login";
        }

        model.addAttribute("hospital", hospital);
        model.addAttribute("currentPage", "donor-leaderboard");

        return "hospital/donor-leaderboard";
    }

    /**
     * Get System Users Leaderboard (based on donation count)
     */
    @GetMapping("/api/leaderboard/system-users")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getSystemUsersLeaderboard(HttpSession session) {
        try {
            Long hospitalId = (Long) session.getAttribute("hospitalId");
            if (hospitalId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("success", false, "message", "Unauthorized"));
            }

            // Get all system user donations and count them
            List<com.LifeSaverBD.BMS.entity.DonationHistory> allDonations
                    = donationHistoryRepository.findByHospitalIdOrderByDonationDateDesc(hospitalId);

            // Group by donor and count donations
            Map<String, Map<String, Object>> donorMap = new HashMap<>();

            for (com.LifeSaverBD.BMS.entity.DonationHistory donation : allDonations) {
                if ("SYSTEM_USER".equals(donation.getDonorType()) && donation.getDonorId() != null) {
                    String key = donation.getDonorId().toString();

                    if (!donorMap.containsKey(key)) {
                        Map<String, Object> donorData = new HashMap<>();
                        donorData.put("donorId", donation.getDonorId());
                        donorData.put("donorName", donation.getDonorName());
                        donorData.put("bloodGroup", donation.getDonorBloodGroup());
                        donorData.put("phone", donation.getDonorPhone());
                        donorData.put("donationCount", 0);
                        donorData.put("totalUnits", 0);
                        donorData.put("lastDonationDate", donation.getDonationDate());
                        donorMap.put(key, donorData);
                    }

                    Map<String, Object> donorData = donorMap.get(key);
                    donorData.put("donationCount", (Integer) donorData.get("donationCount") + 1);
                    donorData.put("totalUnits", (Integer) donorData.get("totalUnits") + donation.getUnitsCollected());
                }
            }

            // Convert to list and sort by donation count
            List<Map<String, Object>> leaderboard = new ArrayList<>(donorMap.values());
            leaderboard.sort((a, b)
                    -> Integer.compare((Integer) b.get("donationCount"), (Integer) a.get("donationCount"))
            );

            // Add rank
            for (int i = 0; i < leaderboard.size(); i++) {
                leaderboard.get(i).put("rank", i + 1);
            }

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "leaderboard", leaderboard,
                    "totalDonors", leaderboard.size()
            ));

        } catch (Exception e) {
            System.err.println("❌ Error fetching system users leaderboard: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "Error fetching leaderboard"));
        }
    }

    /**
     * Get Hospital Donors Leaderboard
     */
    @GetMapping("/api/leaderboard/hospital-donors")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getHospitalDonorsLeaderboard(HttpSession session) {
        try {
            Long hospitalId = (Long) session.getAttribute("hospitalId");
            if (hospitalId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("success", false, "message", "Unauthorized"));
            }

            // Get all hospital donor donations
            List<com.LifeSaverBD.BMS.entity.DonationHistory> allDonations
                    = donationHistoryRepository.findByHospitalIdOrderByDonationDateDesc(hospitalId);

            // Group by donor and count donations
            Map<String, Map<String, Object>> donorMap = new HashMap<>();

            for (com.LifeSaverBD.BMS.entity.DonationHistory donation : allDonations) {
                if ("HOSPITAL_DONOR".equals(donation.getDonorType()) && donation.getDonorId() != null) {
                    String key = donation.getDonorId().toString();

                    if (!donorMap.containsKey(key)) {
                        Map<String, Object> donorData = new HashMap<>();
                        donorData.put("donorId", donation.getDonorId());
                        donorData.put("donorName", donation.getDonorName());
                        donorData.put("bloodGroup", donation.getDonorBloodGroup());
                        donorData.put("phone", donation.getDonorPhone());
                        donorData.put("donationCount", 0);
                        donorData.put("totalUnits", 0);
                        donorData.put("lastDonationDate", donation.getDonationDate());
                        donorMap.put(key, donorData);
                    }

                    Map<String, Object> donorData = donorMap.get(key);
                    donorData.put("donationCount", (Integer) donorData.get("donationCount") + 1);
                    donorData.put("totalUnits", (Integer) donorData.get("totalUnits") + donation.getUnitsCollected());
                }
            }

            // Convert to list and sort by donation count
            List<Map<String, Object>> leaderboard = new ArrayList<>(donorMap.values());
            leaderboard.sort((a, b)
                    -> Integer.compare((Integer) b.get("donationCount"), (Integer) a.get("donationCount"))
            );

            // Add rank
            for (int i = 0; i < leaderboard.size(); i++) {
                leaderboard.get(i).put("rank", i + 1);
            }

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "leaderboard", leaderboard,
                    "totalDonors", leaderboard.size()
            ));

        } catch (Exception e) {
            System.err.println("❌ Error fetching hospital donors leaderboard: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "Error fetching leaderboard"));
        }
    }

    // ========================================
    // CAMPAIGN MANAGEMENT ENDPOINTS
    // ========================================
    /**
     * Show Create Campaign Page
     */
    @GetMapping("/create-campaign")
    public String createCampaignPage(HttpSession session, Model model) {
        User loggedInUser = (User) session.getAttribute("user");

        System.out.println("🔍 Create Campaign - User: " + (loggedInUser != null ? loggedInUser.getEmail() : "NULL"));

        if (loggedInUser == null) {
            System.out.println("❌ User is null, redirecting to login");
            return "redirect:/login";
        }

        System.out.println("🔍 User Role: " + loggedInUser.getRole());

        if (loggedInUser.getRole() != User.UserRole.HOSPITAL) {
            System.out.println("❌ Not a hospital user, redirecting");
            return "redirect:/user/dashboard";
        }

        // Try finding by user first, fallback to email
        Hospital hospital = hospitalRepository.findByUser(loggedInUser).orElse(null);
        if (hospital == null) {
            System.out.println("⚠️ Hospital not found by user, trying by email: " + loggedInUser.getEmail());
            hospital = hospitalRepository.findByHospitalEmail(loggedInUser.getEmail()).orElse(null);
        }

        System.out.println("🔍 Hospital found: " + (hospital != null ? hospital.getHospitalName() : "NULL"));

        if (hospital == null) {
            System.out.println("❌ Hospital not found, redirecting to dashboard");
            return "redirect:/hospital/dashboard";
        }

        System.out.println("✅ Loading create-campaign page for: " + hospital.getHospitalName());
        model.addAttribute("hospital", hospital);
        model.addAttribute("user", loggedInUser);
        return "hospital/create-campaign";
    }

    /**
     * Get All Campaigns (with filters)
     */
    @GetMapping("/api/campaigns")
    @ResponseBody
    public ResponseEntity<?> getCampaigns(
            HttpSession session,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String status,
            @org.springframework.web.bind.annotation.RequestParam(required = false) String search
    ) {
        try {
            User loggedInUser = (User) session.getAttribute("user");
            if (loggedInUser == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("success", false, "message", "Please login"));
            }

            Hospital hospital = hospitalRepository.findByUser(loggedInUser).orElse(null);
            if (hospital == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Map.of("success", false, "message", "Hospital not found"));
            }

            List<com.LifeSaverBD.BMS.entity.Campaign> campaigns;

            // Apply filters
            if (search != null && !search.trim().isEmpty()) {
                campaigns = campaignRepository.searchCampaigns(hospital.getId(), search);
            } else if (status != null && !status.isEmpty()) {
                campaigns = campaignRepository.findByHospitalIdAndStatusOrderByCampaignDateDesc(hospital.getId(), status);
            } else {
                campaigns = campaignRepository.findByHospitalIdOrderByCampaignDateDesc(hospital.getId());
            }

            // Get statistics
            long totalCampaigns = campaignRepository.countByHospitalId(hospital.getId());
            long upcomingCount = campaignRepository.countByHospitalIdAndStatus(hospital.getId(), "UPCOMING");
            long ongoingCount = campaignRepository.countByHospitalIdAndStatus(hospital.getId(), "ONGOING");
            long completedCount = campaignRepository.countByHospitalIdAndStatus(hospital.getId(), "COMPLETED");
            Integer totalDonors = campaignRepository.getTotalDonorsFromCampaigns(hospital.getId());
            Integer totalUnits = campaignRepository.getTotalUnitsFromCampaigns(hospital.getId());

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "campaigns", campaigns,
                    "statistics", Map.of(
                            "total", totalCampaigns,
                            "upcoming", upcomingCount,
                            "ongoing", ongoingCount,
                            "completed", completedCount,
                            "totalDonors", totalDonors != null ? totalDonors : 0,
                            "totalUnits", totalUnits != null ? totalUnits : 0
                    )
            ));

        } catch (Exception e) {
            System.err.println("❌ Error fetching campaigns: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "Error fetching campaigns"));
        }
    }

    /**
     * Create New Campaign
     */
    @PostMapping("/api/campaigns")
    @ResponseBody
    public ResponseEntity<?> createCampaign(@RequestBody com.LifeSaverBD.BMS.entity.Campaign campaign, HttpSession session) {
        try {
            User loggedInUser = (User) session.getAttribute("user");
            if (loggedInUser == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("success", false, "message", "Please login"));
            }

            Hospital hospital = hospitalRepository.findByUser(loggedInUser).orElse(null);
            if (hospital == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Map.of("success", false, "message", "Hospital not found"));
            }

            // Set hospital ID and audit fields
            campaign.setHospitalId(hospital.getId());
            campaign.setCreatedBy(hospital.getHospitalName());

            // Set default values
            if (campaign.getStatus() == null || campaign.getStatus().isEmpty()) {
                campaign.setStatus("UPCOMING");
            }
            if (campaign.getActualDonors() == null) {
                campaign.setActualDonors(0);
            }
            if (campaign.getActualUnitsCollected() == null) {
                campaign.setActualUnitsCollected(0);
            }
            if (campaign.getRegisteredParticipants() == null) {
                campaign.setRegisteredParticipants(0);
            }

            com.LifeSaverBD.BMS.entity.Campaign savedCampaign = campaignRepository.save(campaign);

            System.out.println("✅ Campaign created successfully: " + savedCampaign.getCampaignName());

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Campaign created successfully",
                    "campaign", savedCampaign
            ));

        } catch (Exception e) {
            System.err.println("❌ Error creating campaign: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "Error creating campaign: " + e.getMessage()));
        }
    }

    /**
     * Get Campaign Details
     */
    @GetMapping("/api/campaigns/{id}")
    @ResponseBody
    public ResponseEntity<?> getCampaignDetails(@PathVariable Long id, HttpSession session) {
        try {
            User loggedInUser = (User) session.getAttribute("user");
            if (loggedInUser == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("success", false, "message", "Please login"));
            }

            Hospital hospital = hospitalRepository.findByUser(loggedInUser).orElse(null);
            if (hospital == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Map.of("success", false, "message", "Hospital not found"));
            }

            com.LifeSaverBD.BMS.entity.Campaign campaign = campaignRepository.findById(id).orElse(null);
            if (campaign == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("success", false, "message", "Campaign not found"));
            }

            // Verify the campaign belongs to this hospital
            if (!campaign.getHospitalId().equals(hospital.getId())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("success", false, "message", "Unauthorized access"));
            }

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "campaign", campaign
            ));

        } catch (Exception e) {
            System.err.println("❌ Error fetching campaign details: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "Error fetching campaign"));
        }
    }

    /**
     * Update Campaign
     */
    @PutMapping("/api/campaigns/{id}")
    @ResponseBody
    public ResponseEntity<?> updateCampaign(@PathVariable Long id, @RequestBody com.LifeSaverBD.BMS.entity.Campaign updatedCampaign, HttpSession session) {
        try {
            User loggedInUser = (User) session.getAttribute("user");
            if (loggedInUser == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("success", false, "message", "Please login"));
            }

            Hospital hospital = hospitalRepository.findByUser(loggedInUser).orElse(null);
            if (hospital == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Map.of("success", false, "message", "Hospital not found"));
            }

            com.LifeSaverBD.BMS.entity.Campaign existingCampaign = campaignRepository.findById(id).orElse(null);
            if (existingCampaign == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("success", false, "message", "Campaign not found"));
            }

            // Verify ownership
            if (!existingCampaign.getHospitalId().equals(hospital.getId())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("success", false, "message", "Unauthorized access"));
            }

            // Update fields
            existingCampaign.setCampaignName(updatedCampaign.getCampaignName());
            existingCampaign.setCampaignType(updatedCampaign.getCampaignType());
            existingCampaign.setDescription(updatedCampaign.getDescription());
            existingCampaign.setCampaignDate(updatedCampaign.getCampaignDate());
            existingCampaign.setStartTime(updatedCampaign.getStartTime());
            existingCampaign.setEndTime(updatedCampaign.getEndTime());
            existingCampaign.setVenue(updatedCampaign.getVenue());
            existingCampaign.setAddress(updatedCampaign.getAddress());
            existingCampaign.setCity(updatedCampaign.getCity());
            existingCampaign.setDistrict(updatedCampaign.getDistrict());
            existingCampaign.setPostalCode(updatedCampaign.getPostalCode());
            existingCampaign.setTargetDonors(updatedCampaign.getTargetDonors());
            existingCampaign.setTargetUnits(updatedCampaign.getTargetUnits());
            existingCampaign.setBloodGroupsNeeded(updatedCampaign.getBloodGroupsNeeded());
            existingCampaign.setRegistrationRequired(updatedCampaign.getRegistrationRequired());
            existingCampaign.setRegistrationLink(updatedCampaign.getRegistrationLink());
            existingCampaign.setContactPerson(updatedCampaign.getContactPerson());
            existingCampaign.setContactPhone(updatedCampaign.getContactPhone());
            existingCampaign.setContactEmail(updatedCampaign.getContactEmail());
            existingCampaign.setStatus(updatedCampaign.getStatus());
            existingCampaign.setActualDonors(updatedCampaign.getActualDonors());
            existingCampaign.setActualUnitsCollected(updatedCampaign.getActualUnitsCollected());
            existingCampaign.setRegisteredParticipants(updatedCampaign.getRegisteredParticipants());
            existingCampaign.setSpecialInstructions(updatedCampaign.getSpecialInstructions());
            existingCampaign.setFacilitiesAvailable(updatedCampaign.getFacilitiesAvailable());
            existingCampaign.setOrganizedBy(updatedCampaign.getOrganizedBy());
            existingCampaign.setSponsors(updatedCampaign.getSponsors());
            existingCampaign.setFacebookEventLink(updatedCampaign.getFacebookEventLink());
            existingCampaign.setIsPublic(updatedCampaign.getIsPublic());
            existingCampaign.setIsFeatured(updatedCampaign.getIsFeatured());

            com.LifeSaverBD.BMS.entity.Campaign saved = campaignRepository.save(existingCampaign);

            System.out.println("✅ Campaign updated successfully: " + saved.getCampaignName());

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Campaign updated successfully",
                    "campaign", saved
            ));

        } catch (Exception e) {
            System.err.println("❌ Error updating campaign: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "Error updating campaign"));
        }
    }

    /**
     * Delete Campaign
     */
    @DeleteMapping("/api/campaigns/{id}")
    @ResponseBody
    public ResponseEntity<?> deleteCampaign(@PathVariable Long id, HttpSession session) {
        try {
            User loggedInUser = (User) session.getAttribute("user");
            if (loggedInUser == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("success", false, "message", "Please login"));
            }

            Hospital hospital = hospitalRepository.findByUser(loggedInUser).orElse(null);
            if (hospital == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Map.of("success", false, "message", "Hospital not found"));
            }

            com.LifeSaverBD.BMS.entity.Campaign campaign = campaignRepository.findById(id).orElse(null);
            if (campaign == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("success", false, "message", "Campaign not found"));
            }

            // Verify ownership
            if (!campaign.getHospitalId().equals(hospital.getId())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("success", false, "message", "Unauthorized access"));
            }

            campaignRepository.deleteById(id);

            System.out.println("✅ Campaign deleted successfully: " + campaign.getCampaignName());

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Campaign deleted successfully"
            ));

        } catch (Exception e) {
            System.err.println("❌ Error deleting campaign: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "Error deleting campaign"));
        }
    }
}

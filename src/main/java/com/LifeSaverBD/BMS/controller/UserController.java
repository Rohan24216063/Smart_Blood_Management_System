package com.LifeSaverBD.BMS.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.LifeSaverBD.BMS.entity.Achievement;
import com.LifeSaverBD.BMS.entity.BloodRequest;
import com.LifeSaverBD.BMS.entity.Donation;
import com.LifeSaverBD.BMS.entity.Friendship;
import com.LifeSaverBD.BMS.entity.Post;
import com.LifeSaverBD.BMS.entity.User;
import com.LifeSaverBD.BMS.repository.AchievementRepository;
import com.LifeSaverBD.BMS.repository.BloodRequestRepository;
import com.LifeSaverBD.BMS.repository.DonationRepository;
import com.LifeSaverBD.BMS.repository.UserRepository;
import com.LifeSaverBD.BMS.service.DashboardService;
import com.LifeSaverBD.BMS.service.DonationService;
import com.LifeSaverBD.BMS.service.FeedbackService;
import com.LifeSaverBD.BMS.service.FriendService;
import com.LifeSaverBD.BMS.service.LeaderboardService;
import com.LifeSaverBD.BMS.service.PostService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/user")
public class UserController {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private FriendService friendService;
    
    @Autowired
    private PostService postService;
    
    @Autowired
    private DonationService donationService;
    
    @Autowired
    private DonationRepository donationRepository;
    
    @Autowired
    private BloodRequestRepository bloodRequestRepository;
    
    @Autowired
    private AchievementRepository achievementRepository;
    
    @Autowired
    private DashboardService dashboardService;
    
    @Autowired
    private LeaderboardService leaderboardService;
    
    @Autowired
    private FeedbackService feedbackService;
    
    @Autowired
    private com.LifeSaverBD.BMS.service.MessageService messageService;
    
    @Autowired
    private com.LifeSaverBD.BMS.service.NotificationService notificationService;
    
    @Autowired
    private com.LifeSaverBD.BMS.service.CampaignEventService campaignEventService;
    
    @Autowired
    private com.LifeSaverBD.BMS.service.OrganizationService organizationService;
    
    @Autowired
    private com.LifeSaverBD.BMS.service.AIAssistanceService aiAssistanceService;
    
    // Blood request methods moved to BloodRequestController
    
    @GetMapping("/settings")
    public String showSettings(HttpSession session, Model model) {
        // Check if user is logged in
        String accountType = (String) session.getAttribute("accountType");
        
        if (accountType == null) {
            return "redirect:/login";
        }
        
        return "user/settings";
    }
    
    @GetMapping("/newsfeed")
    public String showNewsfeed(HttpSession session, Model model) {
        // Check if user is logged in
        String accountType = (String) session.getAttribute("accountType");
        
        if (accountType == null) {
            return "redirect:/login";
        }
        
        // Add user info to model based on account type
        if ("USER".equals(accountType)) {
            model.addAttribute("userName", session.getAttribute("userName"));
            model.addAttribute("userEmail", session.getAttribute("userEmail"));
            model.addAttribute("accountType", "USER");
        } else if ("HOSPITAL".equals(accountType)) {
            model.addAttribute("userName", session.getAttribute("hospitalName"));
            model.addAttribute("userEmail", session.getAttribute("hospitalEmail"));
            model.addAttribute("accountType", "HOSPITAL");
        } else if ("ORGANIZATION".equals(accountType)) {
            model.addAttribute("userName", session.getAttribute("organizationName"));
            model.addAttribute("userEmail", session.getAttribute("organizationEmail"));
            model.addAttribute("accountType", "ORGANIZATION");
        }
        
        return "user/newsfeed";
    }

    @GetMapping("/blood-requests")
    public String showBloodRequests(HttpSession session, Model model) {
        // Check if user is logged in
        String accountType = (String) session.getAttribute("accountType");
        
        if (accountType == null) {
            return "redirect:/login";
        }
        
        // Add user info to model based on account type
        if ("USER".equals(accountType)) {
            model.addAttribute("userName", session.getAttribute("userName"));
            model.addAttribute("userEmail", session.getAttribute("userEmail"));
            model.addAttribute("accountType", "USER");
        } else if ("HOSPITAL".equals(accountType)) {
            model.addAttribute("userName", session.getAttribute("hospitalName"));
            model.addAttribute("userEmail", session.getAttribute("hospitalEmail"));
            model.addAttribute("accountType", "HOSPITAL");
        } else if ("ORGANIZATION".equals(accountType)) {
            model.addAttribute("userName", session.getAttribute("organizationName"));
            model.addAttribute("userEmail", session.getAttribute("organizationEmail"));
            model.addAttribute("accountType", "ORGANIZATION");
        }
        
        return "user/blood-requests";
    }

    @GetMapping("/become-donor")
    public String becomeDonor(HttpSession session, Model model) {
        // Check if user is logged in
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/login";
        }
        
        String accountType = (String) session.getAttribute("accountType");
        if (accountType == null) {
            return "redirect:/login";
        }
        
        // Add user info to model
        model.addAttribute("userName", session.getAttribute("userName"));
        model.addAttribute("userEmail", session.getAttribute("userEmail"));
        model.addAttribute("accountType", accountType);
        
        return "user/donor-registration";
    }
    
    @GetMapping("/dashboard")
    public String showDashboard(HttpSession session, Model model) {
        // Check if user is logged in
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/login";
        }
        
        String accountType = (String) session.getAttribute("accountType");
        if (accountType == null) {
            return "redirect:/login";
        }
        
        // Add user info to model
        model.addAttribute("userName", session.getAttribute("userName"));
        model.addAttribute("userEmail", session.getAttribute("userEmail"));
        model.addAttribute("accountType", accountType);
        model.addAttribute("userId", userId);
        
        return "user/dashboard";
    }
    
    @GetMapping("/api/dashboard/data")
    @ResponseBody
    public ResponseEntity<?> getDashboardData(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Not authenticated"));
        }
        
        try {
            Map<String, Object> dashboardData = dashboardService.getDashboardData(userId);
            return ResponseEntity.ok(Map.of(
                "success", true,
                "data", dashboardData
            ));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of(
                "success", false,
                "error", e.getMessage()
            ));
        }
    }
    
    @GetMapping("/donation-history")
    public String showDonationHistory(HttpSession session, Model model) {
        // Check if user is logged in
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/login";
        }
        
        String accountType = (String) session.getAttribute("accountType");
        if (accountType == null) {
            return "redirect:/login";
        }
        
        // Add user info to model
        model.addAttribute("userName", session.getAttribute("userName"));
        model.addAttribute("userEmail", session.getAttribute("userEmail"));
        model.addAttribute("accountType", accountType);
        model.addAttribute("userId", userId);
        
        return "user/donation-history";
    }
    
    // API endpoints for donation history
    @GetMapping("/api/donation-history/statistics")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getDonationStatistics(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.status(401).build();
        }
        
        Map<String, Object> stats = donationService.getDonationStatistics(userId);
        return ResponseEntity.ok(stats);
    }
    
    @GetMapping("/api/donation-history/records")
    @ResponseBody
    public ResponseEntity<List<Map<String, Object>>> getDonationRecords(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.status(401).build();
        }
        
        List<Map<String, Object>> records = donationService.getDonationRecords(userId);
        return ResponseEntity.ok(records);
    }
    
    @GetMapping("/api/donation-history/insights")
    @ResponseBody
    public ResponseEntity<List<Map<String, String>>> getSmartInsights(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.status(401).build();
        }
        
        List<Map<String, String>> insights = donationService.getSmartInsights(userId);
        return ResponseEntity.ok(insights);
    }
    
    @GetMapping("/profile")
    public String profile(@RequestParam(required = false) Long id, HttpSession session, Model model) {
        return profileView(id, session, model);
    }
    
    @GetMapping("/profile/{id}")
    public String profileById(@PathVariable Long id, HttpSession session, Model model) {
        return profileView(id, session, model);
    }
    
    private String profileView(Long id, HttpSession session, Model model) {
        // Get logged-in user
        Long loggedInUserId = (Long) session.getAttribute("userId");
        if (loggedInUserId == null) {
            return "redirect:/login";
        }
        
        // Get logged-in user object
        User loggedInUser = userRepository.findById(loggedInUserId).orElse(null);
        
        // Determine which user's profile to show
        Long profileUserId = (id != null) ? id : loggedInUserId;
        
        User profileUser = userRepository.findById(profileUserId).orElse(null);
        if (profileUser == null) {
            return "redirect:/user/friends";
        }
        
        // Check if viewing own profile or friend's profile
        boolean isOwnProfile = profileUserId.equals(loggedInUserId);
        
        // ===== REAL DATA FROM DATABASE =====
        
        // 1. Get Donation Statistics
        Long totalDonations = donationRepository.countByDonor(profileUser);
        Integer totalUnits = donationRepository.getTotalUnitsDonatedByDonor(profileUser);
        // Calculate lives saved (1 unit = 3 lives approximately)
        Integer livesSaved = (totalUnits != null ? totalUnits : 0) * 3;
        
        // 2. Get Friend Count
        Long friendCount = friendService.getFriendsCount(profileUserId);
        
        // 3. Get Active Blood Requests Count (PENDING status means active)
        Long activeRequests = bloodRequestRepository.countByUserAndStatus(profileUser, BloodRequest.RequestStatus.PENDING);
        
        // 4. Prepare Stats Map
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalDonations", totalDonations);
        stats.put("totalUnits", totalUnits != null ? totalUnits : 0);
        stats.put("livesSaved", livesSaved);
        stats.put("totalFriends", friendCount);
        stats.put("activeRequests", activeRequests);
        
        // 5. Get User's Posts for Timeline (limit to 50 for performance)
        List<Post> userPosts = postService.getPostsByUser(profileUserId);
        
        // 6. Get Donations History for Donations Tab
        List<Donation> donations = donationRepository.findTop10ByDonorOrderByDonationDateDesc(profileUser);
        
        // 7. Get Blood Requests for Requests Tab
        List<BloodRequest> bloodRequests = bloodRequestRepository.findByUserOrderByCreatedAtDesc(profileUser);
        
        // 8. Get Friends List for Friends Tab
        List<User> friends = friendService.getFriends(profileUserId);
        
        // 9. Get Achievements for Achievements Tab
        List<Achievement> achievements = achievementRepository.findByUserOrderByEarnedAtDesc(profileUser);
        Long achievementCount = achievementRepository.countByUser(profileUser);
        
        // Calculate achievement level (1 level per 10 donations)
        int level = (int) Math.floor(totalDonations / 10.0) + 1;
        int nextLevelProgress = (int) (totalDonations % 10);
        
        // 10. Add all data to model
        model.addAttribute("user", profileUser);
        model.addAttribute("loggedInUser", loggedInUser);
        model.addAttribute("stats", stats);
        model.addAttribute("isOwnProfile", isOwnProfile);
        
        // Tab-specific data
        model.addAttribute("posts", userPosts);
        model.addAttribute("donations", donations);
        model.addAttribute("bloodRequests", bloodRequests);
        model.addAttribute("friends", friends);
        model.addAttribute("achievements", achievements);
        model.addAttribute("achievementCount", achievementCount);
        model.addAttribute("level", level);
        model.addAttribute("nextLevelProgress", nextLevelProgress);
        
        return "user/profile-new";  // Using new Facebook-style template
    }
    
    @GetMapping("/ai-assistance")
    public String aiAssistance(HttpSession session, Model model) {
        // Check if user is logged in
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/login";
        }
        
        String accountType = (String) session.getAttribute("accountType");
        if (accountType == null) {
            return "redirect:/login";
        }
        
        // Add user info to model
        model.addAttribute("userName", session.getAttribute("userName"));
        model.addAttribute("userEmail", session.getAttribute("userEmail"));
        model.addAttribute("accountType", accountType);
        
        return "user/ai-assistance";
    }
    
    @GetMapping("/help-support")
    public String helpSupport(HttpSession session, Model model) {
        // Check if user is logged in
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/login";
        }
        
        String accountType = (String) session.getAttribute("accountType");
        if (accountType == null) {
            return "redirect:/login";
        }
        
        // Add user info to model
        model.addAttribute("userName", session.getAttribute("userName"));
        model.addAttribute("userEmail", session.getAttribute("userEmail"));
        model.addAttribute("accountType", accountType);
        
        return "user/help-support";
    }
    
    @PostMapping("/api/ai-assistance/chat")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> aiChat(@RequestBody Map<String, Object> request, HttpSession session) {
        System.out.println("\n╔════════════════════════════════════════╗");
        System.out.println("║   🤖 AI Chat Request Received          ║");
        System.out.println("╚════════════════════════════════════════╝");
        
        // Check if user is logged in
        Long userId = (Long) session.getAttribute("userId");
        String userName = (String) session.getAttribute("userName");
        System.out.println("👤 User: " + userName + " (ID: " + userId + ")");
        
        if (userId == null) {
            System.out.println("❌ Authentication failed - User not logged in");
            return ResponseEntity.status(401).body(Map.of("error", "Not authenticated"));
        }
        
        try {
            // Get messages from request
            @SuppressWarnings("unchecked")
            List<Map<String, String>> messages = (List<Map<String, String>>) request.get("messages");
            
            if (messages == null || messages.isEmpty()) {
                System.out.println("❌ No messages provided in request");
                return ResponseEntity.badRequest().body(Map.of("error", "No messages provided"));
            }
            
            System.out.println("📝 Number of messages: " + messages.size());
            
            // Call OpenAI API through service
            System.out.println("🚀 Forwarding to AI Assistant Service...\n");
            Map<String, Object> response = aiAssistanceService.getChatCompletion(messages);
            
            if (response.containsKey("error")) {
                System.out.println("\n❌ AI Service Error: " + response.get("error"));
                System.out.println("════════════════════════════════════════\n");
                return ResponseEntity.status(500).body(response);
            }
            
            System.out.println("\n✅ AI Response generated successfully!");
            System.out.println("════════════════════════════════════════\n");
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            System.err.println("\n❌ Exception in AI Chat endpoint:");
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
            System.out.println("════════════════════════════════════════\n");
            return ResponseEntity.status(500).body(Map.of("error", "Server error: " + e.getMessage()));
        }
    }
    
    @GetMapping("/friends")
    public String friends(HttpSession session, Model model) {
        // Get logged-in user
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/login";
        }
        
        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            return "redirect:/login";
        }
        
        // Fetch real data from database
        List<User> friendSuggestions = friendService.getFriendSuggestions(userId, 20);
        List<Friendship> incomingRequests = friendService.getIncomingRequests(userId);
        List<Friendship> outgoingRequests = friendService.getOutgoingRequests(userId);
        List<User> friends = friendService.getFriends(userId);
        Long friendsCount = friendService.getFriendsCount(userId);
        
        // Add data to model
        model.addAttribute("user", user);
        model.addAttribute("loggedInUser", user); // For accessing blood group
        model.addAttribute("friendSuggestions", friendSuggestions);
        model.addAttribute("incomingRequests", incomingRequests);
        model.addAttribute("outgoingRequests", outgoingRequests);
        model.addAttribute("friends", friends);
        model.addAttribute("friendsCount", friendsCount);
        model.addAttribute("friendService", friendService); // For checking friendship status
        
        // Add user's blood group to session for filter
        session.setAttribute("bloodGroup", user.getBloodGroup());
        
        return "user/friends";
    }
    
    // =============== LEADERBOARD ENDPOINTS ===============
    
    @GetMapping("/leaderboard")
    public String showLeaderboard(HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/login";
        }
        
        model.addAttribute("userName", session.getAttribute("userName"));
        model.addAttribute("userEmail", session.getAttribute("userEmail"));
        
        return "user/leaderboard";
    }
    
    @GetMapping("/api/leaderboard/data")
    @ResponseBody
    public ResponseEntity<?> getLeaderboardData(
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String bloodGroup,
            @RequestParam(required = false) String timeRange,
            HttpSession session) {
        
        Long userId = (Long) session.getAttribute("userId");
        
        try {
            Map<String, Object> leaderboardData = leaderboardService.getLeaderboard(
                city, bloodGroup, timeRange, userId
            );
            return ResponseEntity.ok(Map.of("success", true, "data", leaderboardData));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    @GetMapping("/api/leaderboard/stats")
    @ResponseBody
    public ResponseEntity<?> getLeaderboardStats() {
        try {
            Map<String, Object> stats = leaderboardService.getLeaderboardStats();
            return ResponseEntity.ok(Map.of("success", true, "data", stats));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    @GetMapping("/api/leaderboard/filters")
    @ResponseBody
    public ResponseEntity<?> getFilterOptions() {
        try {
            Map<String, Object> options = leaderboardService.getFilterOptions();
            return ResponseEntity.ok(Map.of("success", true, "data", options));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    @GetMapping("/api/leaderboard/hall-of-fame")
    @ResponseBody
    public ResponseEntity<?> getHallOfFame(@RequestParam(defaultValue = "10") int limit) {
        try {
            List<Map<String, Object>> hallOfFame = leaderboardService.getHallOfFame(limit);
            return ResponseEntity.ok(Map.of("success", true, "data", hallOfFame));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    @GetMapping("/api/leaderboard/monthly-growth")
    @ResponseBody
    public ResponseEntity<?> getMonthlyGrowth() {
        try {
            Map<String, Object> growth = leaderboardService.getMonthlyGrowth();
            return ResponseEntity.ok(Map.of("success", true, "data", growth));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    // ==================== FEEDBACK ENDPOINTS ====================
    
    @GetMapping("/feedback")
    public String showFeedbackPage(HttpSession session, Model model) {
        String email = (String) session.getAttribute("userEmail");
        if (email == null) {
            return "redirect:/login";
        }
        
        User user = userRepository.findByEmail(email).orElse(null);
        if (user == null) {
            return "redirect:/login";
        }
        
        model.addAttribute("userName", user.getName());
        model.addAttribute("userEmail", email);
        
        return "user/feedback";
    }
    
    // ==================== MESSENGER ENDPOINT ====================
    
    @GetMapping("/messenger")
    public String showMessengerPage(HttpSession session, Model model) {
        String email = (String) session.getAttribute("userEmail");
        if (email == null) {
            return "redirect:/login";
        }
        
        User user = userRepository.findByEmail(email).orElse(null);
        if (user == null) {
            return "redirect:/login";
        }
        
        model.addAttribute("userName", user.getName());
        model.addAttribute("userEmail", email);
        
        return "user/messenger";
    }
    
    // ==================== MESSENGER API ENDPOINTS ====================
    
    @GetMapping("/api/messenger/contacts")
    @ResponseBody
    public ResponseEntity<?> getContacts(HttpSession session) {
        try {
            String email = (String) session.getAttribute("userEmail");
            if (email == null) {
                return ResponseEntity.ok(Map.of("success", false, "message", "Not authenticated"));
            }
            
            User user = userRepository.findByEmail(email).orElse(null);
            if (user == null) {
                return ResponseEntity.ok(Map.of("success", false, "message", "User not found"));
            }
            
            List<Map<String, Object>> contacts = messageService.getAllContacts(user);
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "contacts", contacts
            ));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", "Error: " + e.getMessage()));
        }
    }
    
    @GetMapping("/api/messenger/conversation/{contactId}")
    @ResponseBody
    public ResponseEntity<?> getConversation(@PathVariable Long contactId, HttpSession session) {
        try {
            String email = (String) session.getAttribute("userEmail");
            if (email == null) {
                return ResponseEntity.ok(Map.of("success", false, "message", "Not authenticated"));
            }
            
            User user = userRepository.findByEmail(email).orElse(null);
            if (user == null) {
                return ResponseEntity.ok(Map.of("success", false, "message", "User not found"));
            }
            
            User contact = userRepository.findById(contactId).orElse(null);
            if (contact == null) {
                return ResponseEntity.ok(Map.of("success", false, "message", "Contact not found"));
            }
            
            List<Map<String, Object>> messages = messageService.getFormattedConversation(user, contact);
            
            // Mark messages as read
            messageService.markMessagesAsRead(user, contact);
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "messages", messages,
                "contact", Map.of(
                    "id", contact.getId(),
                    "name", contact.getName(),
                    "email", contact.getEmail(),
                    "profilePicture", ""
                )
            ));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", "Error: " + e.getMessage()));
        }
    }
    
    @org.springframework.web.bind.annotation.PostMapping("/api/messenger/send")
    @ResponseBody
    public ResponseEntity<?> sendMessage(
            @org.springframework.web.bind.annotation.RequestBody Map<String, Object> messageData,
            HttpSession session) {
        try {
            String email = (String) session.getAttribute("userEmail");
            if (email == null) {
                return ResponseEntity.ok(Map.of("success", false, "message", "Not authenticated"));
            }
            
            User sender = userRepository.findByEmail(email).orElse(null);
            if (sender == null) {
                return ResponseEntity.ok(Map.of("success", false, "message", "User not found"));
            }
            
            Long receiverId = Long.parseLong(messageData.get("receiverId").toString());
            User receiver = userRepository.findById(receiverId).orElse(null);
            if (receiver == null) {
                return ResponseEntity.ok(Map.of("success", false, "message", "Receiver not found"));
            }
            
            String content = messageData.get("content").toString();
            String messageType = messageData.getOrDefault("messageType", "TEXT").toString();
            
            com.LifeSaverBD.BMS.entity.Message message = messageService.sendMessage(sender, receiver, content, messageType);
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Message sent successfully",
                "messageId", message.getId(),
                "createdAt", message.getCreatedAt().toString()
            ));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", "Error: " + e.getMessage()));
        }
    }
    
    @GetMapping("/api/messenger/unread-count")
    @ResponseBody
    public ResponseEntity<?> getMessengerUnreadCount(HttpSession session) {
        try {
            String email = (String) session.getAttribute("userEmail");
            if (email == null) {
                return ResponseEntity.ok(Map.of("success", false, "count", 0));
            }
            
            User user = userRepository.findByEmail(email).orElse(null);
            if (user == null) {
                return ResponseEntity.ok(Map.of("success", false, "count", 0));
            }
            
            Long unreadCount = messageService.getUnreadMessageCount(user);
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "count", unreadCount
            ));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "count", 0));
        }
    }
    
    @GetMapping("/api/messenger/search-users")
    @ResponseBody
    public ResponseEntity<?> searchUsers(@RequestParam String query, HttpSession session) {
        try {
            String currentUserEmail = (String) session.getAttribute("userEmail");
            if (currentUserEmail == null) {
                return ResponseEntity.ok(Map.of("success", false, "message", "Not authenticated"));
            }
            
            // Search users by name
            List<User> users = userRepository.findAll().stream()
                .filter(u -> !u.getEmail().equals(currentUserEmail) && 
                            u.getName() != null && 
                            u.getName().toLowerCase().contains(query.toLowerCase()))
                .limit(10)
                .collect(java.util.stream.Collectors.toList());
            
            List<Map<String, Object>> userList = users.stream()
                .map(u -> {
                    Map<String, Object> userMap = new HashMap<>();
                    userMap.put("id", u.getId());
                    userMap.put("name", u.getName());
                    userMap.put("email", u.getEmail());
                    return userMap;
                })
                .collect(java.util.stream.Collectors.toList());
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "users", userList
            ));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", "Error: " + e.getMessage()));
        }
    }
    
    @org.springframework.web.bind.annotation.PostMapping("/api/feedback/submit")
    @ResponseBody
    public ResponseEntity<?> submitFeedback(
            @org.springframework.web.bind.annotation.RequestBody Map<String, Object> feedbackData,
            HttpSession session) {
        try {
            String email = (String) session.getAttribute("userEmail");
            if (email == null) {
                return ResponseEntity.ok(Map.of("success", false, "message", "Not authenticated"));
            }
            
            User user = userRepository.findByEmail(email).orElse(null);
            if (user == null) {
                return ResponseEntity.ok(Map.of("success", false, "message", "User not found"));
            }
            
            // Create feedback object
            com.LifeSaverBD.BMS.entity.Feedback feedback = new com.LifeSaverBD.BMS.entity.Feedback();
            feedback.setUser(user);
            
            // Set type
            String type = (String) feedbackData.get("type");
            feedback.setType(com.LifeSaverBD.BMS.entity.FeedbackType.valueOf(type));
            
            // Common fields
            feedback.setExperience((String) feedbackData.get("experience"));
            feedback.setRating(((Number) feedbackData.get("rating")).intValue());
            feedback.setImprovementSuggestion((String) feedbackData.get("improvementSuggestion"));
            feedback.setIsAnonymous((Boolean) feedbackData.getOrDefault("isAnonymous", false));
            
            // Type-specific fields
            if ("DONOR".equals(type)) {
                feedback.setWouldDonateAgain((Boolean) feedbackData.get("wouldDonateAgain"));
                feedback.setRequestId((String) feedbackData.get("requestId"));
            } else if ("RECIPIENT".equals(type)) {
                if (feedbackData.get("donorBehaviorRating") != null) {
                    feedback.setDonorBehaviorRating(((Number) feedbackData.get("donorBehaviorRating")).intValue());
                }
                if (feedbackData.get("hospitalRating") != null) {
                    feedback.setHospitalRating(((Number) feedbackData.get("hospitalRating")).intValue());
                }
                feedback.setWouldRecommend((Boolean) feedbackData.get("wouldRecommend"));
                feedback.setRecipientName((String) feedbackData.get("recipientName"));
            }
            
            // Submit feedback
            com.LifeSaverBD.BMS.entity.Feedback savedFeedback = feedbackService.submitFeedback(feedback);
            
            return ResponseEntity.ok(Map.of(
                "success", true, 
                "message", "Feedback submitted successfully! Thank you.",
                "feedbackId", savedFeedback.getId()
            ));
            
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", "Error: " + e.getMessage()));
        }
    }
    
    @GetMapping("/api/feedback/stats")
    @ResponseBody
    public ResponseEntity<?> getFeedbackStats() {
        try {
            Map<String, Object> stats = feedbackService.getFeedbackStats();
            return ResponseEntity.ok(Map.of("success", true, "data", stats));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    @GetMapping("/api/feedback/testimonials")
    @ResponseBody
    public ResponseEntity<?> getTestimonials(@RequestParam(defaultValue = "10") int limit) {
        try {
            List<Map<String, Object>> testimonials = feedbackService.getTestimonials(limit);
            return ResponseEntity.ok(Map.of("success", true, "data", testimonials));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    @GetMapping("/api/feedback/recent")
    @ResponseBody
    public ResponseEntity<?> getRecentFeedbacks() {
        try {
            List<Map<String, Object>> feedbacks = feedbackService.getRecentFeedbacks();
            return ResponseEntity.ok(Map.of("success", true, "data", feedbacks));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    @GetMapping("/api/feedback/monthly-trend")
    @ResponseBody
    public ResponseEntity<?> getMonthlyFeedbackTrend() {
        try {
            Map<String, Object> trend = feedbackService.getMonthlyTrend();
            return ResponseEntity.ok(Map.of("success", true, "data", trend));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    // ==================== NOTIFICATIONS ENDPOINT ====================
    
    @GetMapping("/notifications")
    public String showNotificationsPage(HttpSession session, Model model) {
        String email = (String) session.getAttribute("userEmail");
        if (email == null) {
            return "redirect:/login";
        }
        
        User user = userRepository.findByEmail(email).orElse(null);
        if (user == null) {
            return "redirect:/login";
        }
        
        model.addAttribute("userName", user.getName());
        model.addAttribute("userEmail", email);
        
        return "user/notifications";
    }
    
    // ==================== NOTIFICATION API ENDPOINTS ====================
    
    @GetMapping("/api/notifications/all")
    @ResponseBody
    public ResponseEntity<?> getAllNotifications(HttpSession session) {
        try {
            String email = (String) session.getAttribute("userEmail");
            if (email == null) {
                return ResponseEntity.ok(Map.of("success", false, "message", "Not logged in"));
            }
            
            User user = userRepository.findByEmail(email).orElse(null);
            if (user == null) {
                return ResponseEntity.ok(Map.of("success", false, "message", "User not found"));
            }
            
            List<Map<String, Object>> notifications = notificationService.getAllNotifications(user);
            return ResponseEntity.ok(Map.of("success", true, "notifications", notifications));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", "Error: " + e.getMessage()));
        }
    }
    
    @GetMapping("/api/notifications/unread")
    @ResponseBody
    public ResponseEntity<?> getUnreadNotifications(HttpSession session) {
        try {
            String email = (String) session.getAttribute("userEmail");
            if (email == null) {
                return ResponseEntity.ok(Map.of("success", false, "message", "Not logged in"));
            }
            
            User user = userRepository.findByEmail(email).orElse(null);
            if (user == null) {
                return ResponseEntity.ok(Map.of("success", false, "message", "User not found"));
            }
            
            List<Map<String, Object>> notifications = notificationService.getUnreadNotifications(user);
            return ResponseEntity.ok(Map.of("success", true, "notifications", notifications));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", "Error: " + e.getMessage()));
        }
    }
    
    @GetMapping("/api/notifications/count")
    @ResponseBody
    public ResponseEntity<?> getUnreadCount(HttpSession session) {
        try {
            String email = (String) session.getAttribute("userEmail");
            if (email == null) {
                return ResponseEntity.ok(Map.of("success", false, "message", "Not logged in"));
            }
            
            User user = userRepository.findByEmail(email).orElse(null);
            if (user == null) {
                return ResponseEntity.ok(Map.of("success", false, "message", "User not found"));
            }
            
            Long count = notificationService.getUnreadCount(user);
            return ResponseEntity.ok(Map.of("success", true, "count", count));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", "Error: " + e.getMessage()));
        }
    }
    
    @GetMapping("/api/notifications/type/{type}")
    @ResponseBody
    public ResponseEntity<?> getNotificationsByType(HttpSession session, @PathVariable String type) {
        try {
            String email = (String) session.getAttribute("userEmail");
            if (email == null) {
                return ResponseEntity.ok(Map.of("success", false, "message", "Not logged in"));
            }
            
            User user = userRepository.findByEmail(email).orElse(null);
            if (user == null) {
                return ResponseEntity.ok(Map.of("success", false, "message", "User not found"));
            }
            
            List<Map<String, Object>> notifications = notificationService.getNotificationsByType(user, type);
            return ResponseEntity.ok(Map.of("success", true, "notifications", notifications));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", "Error: " + e.getMessage()));
        }
    }
    
    @org.springframework.web.bind.annotation.PostMapping("/api/notifications/mark-read/{id}")
    @ResponseBody
    public ResponseEntity<?> markNotificationAsRead(HttpSession session, @PathVariable Long id) {
        try {
            String email = (String) session.getAttribute("userEmail");
            if (email == null) {
                return ResponseEntity.ok(Map.of("success", false, "message", "Not logged in"));
            }
            
            notificationService.markAsRead(id);
            return ResponseEntity.ok(Map.of("success", true, "message", "Notification marked as read"));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", "Error: " + e.getMessage()));
        }
    }
    
    @org.springframework.web.bind.annotation.PostMapping("/api/notifications/mark-all-read")
    @ResponseBody
    public ResponseEntity<?> markAllNotificationsAsRead(HttpSession session) {
        try {
            String email = (String) session.getAttribute("userEmail");
            if (email == null) {
                return ResponseEntity.ok(Map.of("success", false, "message", "Not logged in"));
            }
            
            User user = userRepository.findByEmail(email).orElse(null);
            if (user == null) {
                return ResponseEntity.ok(Map.of("success", false, "message", "User not found"));
            }
            
            notificationService.markAllAsRead(user);
            return ResponseEntity.ok(Map.of("success", true, "message", "All notifications marked as read"));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", "Error: " + e.getMessage()));
        }
    }
    
    @GetMapping("/api/notifications/search")
    @ResponseBody
    public ResponseEntity<?> searchNotifications(HttpSession session, @RequestParam String keyword) {
        try {
            String email = (String) session.getAttribute("userEmail");
            if (email == null) {
                return ResponseEntity.ok(Map.of("success", false, "message", "Not logged in"));
            }
            
            User user = userRepository.findByEmail(email).orElse(null);
            if (user == null) {
                return ResponseEntity.ok(Map.of("success", false, "message", "User not found"));
            }
            
            List<Map<String, Object>> notifications = notificationService.searchNotifications(user, keyword);
            return ResponseEntity.ok(Map.of("success", true, "notifications", notifications));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", "Error: " + e.getMessage()));
        }
    }
    
    @GetMapping("/api/notifications/stats")
    @ResponseBody
    public ResponseEntity<?> getNotificationStats(HttpSession session) {
        try {
            String email = (String) session.getAttribute("userEmail");
            if (email == null) {
                return ResponseEntity.ok(Map.of("success", false, "message", "Not logged in"));
            }
            
            User user = userRepository.findByEmail(email).orElse(null);
            if (user == null) {
                return ResponseEntity.ok(Map.of("success", false, "message", "User not found"));
            }
            
            Map<String, Object> stats = notificationService.getNotificationStats(user);
            return ResponseEntity.ok(Map.of("success", true, "stats", stats));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", "Error: " + e.getMessage()));
        }
    }
    
    // ==================== CAMPAIGN EVENTS ENDPOINT ====================
    
    @GetMapping("/campaign-events")
    public String showCampaignEventsPage(HttpSession session, Model model) {
        String email = (String) session.getAttribute("userEmail");
        if (email == null) {
            return "redirect:/login";
        }
        
        User user = userRepository.findByEmail(email).orElse(null);
        if (user == null) {
            return "redirect:/login";
        }
        
        model.addAttribute("userName", user.getName());
        model.addAttribute("userEmail", email);
        
        return "user/campaign-events";
    }
    
    // ==================== CAMPAIGN EVENTS API ENDPOINTS ====================
    
    @GetMapping("/api/events/upcoming")
    @ResponseBody
    public ResponseEntity<?> getUpcomingEvents() {
        try {
            List<Map<String, Object>> events = campaignEventService.getUpcomingEvents();
            return ResponseEntity.ok(Map.of("success", true, "events", events));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", "Error: " + e.getMessage()));
        }
    }
    
    @GetMapping("/api/events/all")
    @ResponseBody
    public ResponseEntity<?> getAllEvents() {
        try {
            List<Map<String, Object>> events = campaignEventService.getAllEvents();
            return ResponseEntity.ok(Map.of("success", true, "events", events));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", "Error: " + e.getMessage()));
        }
    }
    
    @GetMapping("/api/events/featured")
    @ResponseBody
    public ResponseEntity<?> getFeaturedEvents() {
        try {
            List<Map<String, Object>> events = campaignEventService.getFeaturedEvents();
            return ResponseEntity.ok(Map.of("success", true, "events", events));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", "Error: " + e.getMessage()));
        }
    }
    
    @GetMapping("/api/events/ongoing")
    @ResponseBody
    public ResponseEntity<?> getOngoingEvents() {
        try {
            List<Map<String, Object>> events = campaignEventService.getOngoingEvents();
            return ResponseEntity.ok(Map.of("success", true, "events", events));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", "Error: " + e.getMessage()));
        }
    }
    
    @GetMapping("/api/events/filter")
    @ResponseBody
    public ResponseEntity<?> getEventsByFilter(@RequestParam String type, @RequestParam String value) {
        try {
            List<Map<String, Object>> events = campaignEventService.getEventsByFilter(type, value);
            return ResponseEntity.ok(Map.of("success", true, "events", events));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", "Error: " + e.getMessage()));
        }
    }
    
    @GetMapping("/api/events/month")
    @ResponseBody
    public ResponseEntity<?> getEventsByMonth(@RequestParam int year, @RequestParam int month) {
        try {
            List<Map<String, Object>> events = campaignEventService.getEventsByMonth(year, month);
            return ResponseEntity.ok(Map.of("success", true, "events", events));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", "Error: " + e.getMessage()));
        }
    }
    
    @GetMapping("/api/events/search")
    @ResponseBody
    public ResponseEntity<?> searchEvents(@RequestParam String keyword) {
        try {
            List<Map<String, Object>> events = campaignEventService.searchEvents(keyword);
            return ResponseEntity.ok(Map.of("success", true, "events", events));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", "Error: " + e.getMessage()));
        }
    }
    
    @GetMapping("/api/events/{id}")
    @ResponseBody
    public ResponseEntity<?> getEventById(@PathVariable Long id) {
        try {
            Map<String, Object> event = campaignEventService.getEventById(id);
            if (event != null) {
                return ResponseEntity.ok(Map.of("success", true, "event", event));
            } else {
                return ResponseEntity.ok(Map.of("success", false, "message", "Event not found"));
            }
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", "Error: " + e.getMessage()));
        }
    }
    
    @GetMapping("/api/events/stats")
    @ResponseBody
    public ResponseEntity<?> getEventStats() {
        try {
            Map<String, Object> stats = campaignEventService.getEventStatistics();
            return ResponseEntity.ok(Map.of("success", true, "stats", stats));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", "Error: " + e.getMessage()));
        }
    }
    
    // ================== ORGANIZATION ENDPOINTS ==================
    
    @GetMapping("/organizations")
    public String showOrganizations() {
        return "user/organizations";
    }
    
    @GetMapping("/organization/{id}")
    public String showOrganizationDetail(@PathVariable Long id, Model model) {
        model.addAttribute("organizationId", id);
        return "user/organization-detail";
    }
    
    @GetMapping("/member-dashboard/{orgId}")
    public String showMemberDashboard(@PathVariable Long orgId, Model model) {
        model.addAttribute("organizationId", orgId);
        return "user/member-dashboard";
    }
    
    @GetMapping("/api/organizations/all")
    @ResponseBody
    public ResponseEntity<?> getAllOrganizations() {
        try {
            Map<String, Object> response = organizationService.getAllOrganizations();
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", "Error: " + e.getMessage()));
        }
    }
    
    @GetMapping("/api/organizations/featured")
    @ResponseBody
    public ResponseEntity<?> getFeaturedOrganizations() {
        try {
            Map<String, Object> response = organizationService.getFeaturedOrganizations();
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", "Error: " + e.getMessage()));
        }
    }
    
    @GetMapping("/api/organizations/search")
    @ResponseBody
    public ResponseEntity<?> searchOrganizations(@RequestParam String keyword) {
        try {
            Map<String, Object> response = organizationService.searchOrganizations(keyword);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", "Error: " + e.getMessage()));
        }
    }
    
    @GetMapping("/api/organizations/filter")
    @ResponseBody
    public ResponseEntity<?> filterOrganizations(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String district,
            @RequestParam(required = false) Boolean hasActiveCampaigns) {
        try {
            Map<String, Object> response = organizationService.filterOrganizations(type, district, hasActiveCampaigns);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", "Error: " + e.getMessage()));
        }
    }
    
    @GetMapping("/api/organizations/{id}")
    @ResponseBody
    public ResponseEntity<?> getOrganizationById(@PathVariable Long id) {
        try {
            Map<String, Object> response = organizationService.getOrganizationById(id);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", "Error: " + e.getMessage()));
        }
    }
    
    @GetMapping("/api/organizations/stats")
    @ResponseBody
    public ResponseEntity<?> getOrganizationStats() {
        try {
            Map<String, Object> stats = organizationService.getOrganizationStats();
            return ResponseEntity.ok(Map.of("success", true, "stats", stats));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", "Error: " + e.getMessage()));
        }
    }
    
    @PostMapping("/api/organizations/{orgId}/join")
    @ResponseBody
    public ResponseEntity<?> joinOrganization(@PathVariable Long orgId, HttpSession session) {
        try {
            Long userId = (Long) session.getAttribute("userId");
            if (userId == null) {
                return ResponseEntity.ok(Map.of("success", false, "message", "Please login first"));
            }
            Map<String, Object> response = organizationService.joinOrganization(orgId, userId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", "Error: " + e.getMessage()));
        }
    }
    
    @GetMapping("/api/organizations/my-memberships")
    @ResponseBody
    public ResponseEntity<?> getMyMemberships(HttpSession session) {
        try {
            Long userId = (Long) session.getAttribute("userId");
            if (userId == null) {
                return ResponseEntity.ok(Map.of("success", false, "message", "Please login first"));
            }
            Map<String, Object> response = organizationService.getUserMemberships(userId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", "Error: " + e.getMessage()));
        }
    }
    
    @GetMapping("/api/organizations/{orgId}/dashboard")
    @ResponseBody
    public ResponseEntity<?> getMemberDashboard(@PathVariable Long orgId, HttpSession session) {
        try {
            Long userId = (Long) session.getAttribute("userId");
            if (userId == null) {
                return ResponseEntity.ok(Map.of("success", false, "message", "Please login first"));
            }
            Map<String, Object> response = organizationService.getMemberDashboard(userId, orgId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", "Error: " + e.getMessage()));
        }
    }
    
    @PostMapping("/api/organizations/{orgId}/leave")
    @ResponseBody
    public ResponseEntity<?> leaveOrganization(@PathVariable Long orgId, HttpSession session) {
        try {
            Long userId = (Long) session.getAttribute("userId");
            if (userId == null) {
                return ResponseEntity.ok(Map.of("success", false, "message", "Please login first"));
            }
            Map<String, Object> response = organizationService.leaveOrganization(userId, orgId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", "Error: " + e.getMessage()));
        }
    }
    
    @GetMapping("/api/organizations/{orgId}/members")
    @ResponseBody
    public ResponseEntity<?> getOrganizationMembers(@PathVariable Long orgId) {
        try {
            Map<String, Object> response = organizationService.getOrganizationMembers(orgId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", "Error: " + e.getMessage()));
        }
    }
    
    @GetMapping("/api/organizations/{orgId}/check-membership")
    @ResponseBody
    public ResponseEntity<?> checkMembershipStatus(@PathVariable Long orgId, HttpSession session) {
        try {
            Long userId = (Long) session.getAttribute("userId");
            if (userId == null) {
                return ResponseEntity.ok(Map.of("success", true, "isMember", false, "status", "NONE"));
            }
            Map<String, Object> response = organizationService.checkMembershipStatus(userId, orgId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", "Error: " + e.getMessage()));
        }
    }
    
    // ==================== MESSENGER MESSAGE ACTIONS ====================
    
    // Update message (Edit)
    @org.springframework.web.bind.annotation.PutMapping("/api/messenger/message/{messageId}")
    @ResponseBody
    public ResponseEntity<?> updateMessage(
            @PathVariable Long messageId,
            @org.springframework.web.bind.annotation.RequestBody Map<String, String> data,
            HttpSession session) {
        try {
            String email = (String) session.getAttribute("userEmail");
            if (email == null) {
                return ResponseEntity.ok(Map.of("success", false, "message", "Not authenticated"));
            }
            
            User currentUser = userRepository.findByEmail(email).orElse(null);
            if (currentUser == null) {
                return ResponseEntity.ok(Map.of("success", false, "message", "User not found"));
            }
            
            String newContent = data.get("content");
            if (newContent == null || newContent.trim().isEmpty()) {
                return ResponseEntity.ok(Map.of("success", false, "message", "Message content cannot be empty"));
            }
            
            com.LifeSaverBD.BMS.entity.Message updatedMessage = messageService.updateMessage(messageId, newContent.trim(), currentUser);
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Message updated successfully",
                "content", updatedMessage.getContent()
            ));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", e.getMessage()));
        }
    }
    
    // Delete message
    @org.springframework.web.bind.annotation.DeleteMapping("/api/messenger/message/{messageId}")
    @ResponseBody
    public ResponseEntity<?> deleteMessage(@PathVariable Long messageId, HttpSession session) {
        try {
            String email = (String) session.getAttribute("userEmail");
            if (email == null) {
                return ResponseEntity.ok(Map.of("success", false, "message", "Not authenticated"));
            }
            
            User currentUser = userRepository.findByEmail(email).orElse(null);
            if (currentUser == null) {
                return ResponseEntity.ok(Map.of("success", false, "message", "User not found"));
            }
            
            messageService.deleteMessage(messageId, currentUser);
            
            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Message deleted successfully"
            ));
        } catch (Exception e) {
            return ResponseEntity.ok(Map.of("success", false, "message", e.getMessage()));
        }
    }
}


package com.LifeSaverBD.BMS.controller;

import java.util.ArrayList;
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

import com.LifeSaverBD.BMS.entity.BloodRequest;
import com.LifeSaverBD.BMS.entity.Campaign;
import com.LifeSaverBD.BMS.entity.Message;
import com.LifeSaverBD.BMS.entity.Organization;
import com.LifeSaverBD.BMS.entity.OrganizationDonor;
import com.LifeSaverBD.BMS.entity.Post;
import com.LifeSaverBD.BMS.entity.User;
import com.LifeSaverBD.BMS.repository.BloodRequestRepository;
import com.LifeSaverBD.BMS.repository.CampaignRepository;
import com.LifeSaverBD.BMS.repository.OrganizationDonorRepository;
import com.LifeSaverBD.BMS.repository.OrganizationRepository;
import com.LifeSaverBD.BMS.repository.PostRepository;
import com.LifeSaverBD.BMS.repository.UserRepository;
import com.LifeSaverBD.BMS.service.MessageService;
import com.LifeSaverBD.BMS.service.PostService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/organization")
public class OrganizationController {

    @Autowired
    private OrganizationRepository organizationRepository;

    @Autowired
    private PostService postService;

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MessageService messageService;

    @Autowired
    private CampaignRepository campaignRepository;

    @Autowired
    private OrganizationDonorRepository organizationDonorRepository;

    @Autowired
    private BloodRequestRepository bloodRequestRepository;

    /**
     * Organization Newsfeed - Main page after login
     */
    @GetMapping("/newsfeed")
    public String organizationNewsfeed(HttpSession session, Model model) {
        Long organizationId = (Long) session.getAttribute("organizationId");
        String accountType = (String) session.getAttribute("accountType");

        if (organizationId == null || !"ORGANIZATION".equals(accountType)) {
            return "redirect:/login";
        }

        // Fetch organization details
        Organization organization = organizationRepository.findById(organizationId).orElse(null);

        if (organization == null) {
            return "redirect:/login";
        }

        // Fetch all posts for newsfeed
        List<Post> posts = postService.getAllPosts();
        System.out.println("🏢 ORGANIZATION NEWSFEED - Total posts fetched: " + (posts != null ? posts.size() : "null"));
        if (posts != null && !posts.isEmpty()) {
            posts.forEach(post -> {
                System.out.println("   - Post ID: " + post.getId() + ", Type: " + post.getPostType());
                System.out.println("     User: " + (post.getUser() != null ? post.getUser().getName() : "null"));
                System.out.println("     Hospital: " + (post.getHospital() != null ? post.getHospital().getHospitalName() : "null"));
                System.out.println("     Organization: " + (post.getOrganization() != null ? post.getOrganization().getOrganizationName() : "null"));
            });
        }

        model.addAttribute("organization", organization);
        model.addAttribute("posts", posts);
        model.addAttribute("notificationCount", 0); // TODO: Implement real notification count
        model.addAttribute("currentPage", "newsfeed");

        return "organization/Organization_Newsfeed";
    }

    /**
     * Organization Dashboard - Redirect to newsfeed
     */
    @GetMapping("/dashboard")
    public String organizationDashboard(HttpSession session, Model model) {
        return organizationNewsfeed(session, model);
    }

    /**
     * Organization Profile Page
     */
    @GetMapping("/profile")
    public String organizationProfile(HttpSession session, Model model) {
        Long organizationId = (Long) session.getAttribute("organizationId");
        String accountType = (String) session.getAttribute("accountType");

        if (organizationId == null || !"ORGANIZATION".equals(accountType)) {
            return "redirect:/login";
        }

        // Fetch organization details
        Organization organization = organizationRepository.findById(organizationId).orElse(null);

        if (organization == null) {
            return "redirect:/login";
        }

        System.out.println("🏢 ORGANIZATION PROFILE - Loading profile for: " + organization.getOrganizationName());

        // Fetch organization's posts for timeline
        List<Post> posts = postRepository.findByOrganizationOrderByCreatedAtDesc(organization);
        System.out.println("📝 Posts found for organization: " + (posts != null ? posts.size() : 0));

        model.addAttribute("organization", organization);
        model.addAttribute("posts", posts);
        model.addAttribute("notificationCount", 0); // TODO: Implement real notification count
        model.addAttribute("currentPage", "profile");

        return "organization/Organization_Profile";
    }

    /**
     * Organization Connected Page
     */
    @GetMapping("/connected")
    public String organizationConnected(HttpSession session, Model model) {
        Long organizationId = (Long) session.getAttribute("organizationId");
        String accountType = (String) session.getAttribute("accountType");

        if (organizationId == null || !"ORGANIZATION".equals(accountType)) {
            return "redirect:/login";
        }

        // Fetch organization details
        Organization organization = organizationRepository.findById(organizationId).orElse(null);

        if (organization == null) {
            return "redirect:/login";
        }

        System.out.println("🏢 ORGANIZATION CONNECTED - Loading connections for: " + organization.getOrganizationName());

        // TODO: Fetch actual connections from database
        model.addAttribute("organization", organization);
        model.addAttribute("connectedUsers", 0);
        model.addAttribute("connectedHospitals", 0);
        model.addAttribute("connectedOrganizations", 0);
        model.addAttribute("notificationCount", 0);
        model.addAttribute("currentPage", "connected");

        return "organization/Organization_Connected";
    }

    // ==================== MESSENGER ENDPOINTS ====================
    /**
     * Organization Messenger Page
     */
    @GetMapping("/messenger")
    public String organizationMessenger(HttpSession session, Model model) {
        Long organizationId = (Long) session.getAttribute("organizationId");
        String accountType = (String) session.getAttribute("accountType");

        if (organizationId == null || !"ORGANIZATION".equals(accountType)) {
            return "redirect:/login";
        }

        Organization organization = organizationRepository.findById(organizationId).orElse(null);
        if (organization == null) {
            return "redirect:/login";
        }

        System.out.println("💬 ORGANIZATION MESSENGER - Loading messenger for: " + organization.getOrganizationName());

        model.addAttribute("organization", organization);
        model.addAttribute("notificationCount", 0);
        model.addAttribute("currentPage", "messenger");

        return "organization/Organization_Messenger";
    }

    /**
     * Get all contacts (Users + Connected Organizations)
     */
    @GetMapping("/api/messenger/contacts")
    public ResponseEntity<Map<String, Object>> getContacts(HttpSession session) {
        Long organizationId = (Long) session.getAttribute("organizationId");
        String accountType = (String) session.getAttribute("accountType");

        Map<String, Object> response = new HashMap<>();

        if (organizationId == null || !"ORGANIZATION".equals(accountType)) {
            response.put("success", false);
            response.put("message", "Unauthorized");
            return ResponseEntity.ok(response);
        }

        Organization organization = organizationRepository.findById(organizationId).orElse(null);
        if (organization == null) {
            response.put("success", false);
            response.put("message", "Organization not found");
            return ResponseEntity.ok(response);
        }

        // Check if organization has associated user
        if (organization.getUser() == null) {
            response.put("success", false);
            response.put("message", "Organization user not found. Please contact admin.");
            return ResponseEntity.ok(response);
        }

        try {
            // Get all contacts for this organization's user
            List<Map<String, Object>> contacts = messageService.getAllContacts(organization.getUser());

            // Add type field to each contact
            for (Map<String, Object> contact : contacts) {
                contact.put("type", "user"); // All are users for now
            }

            // TODO: Add connected organizations to contacts
            // For now, leaving this empty as connection logic needs to be implemented
            response.put("success", true);
            response.put("contacts", contacts);

        } catch (Exception e) {
            System.err.println("❌ Error getting contacts: " + e.getMessage());
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "Error loading contacts");
        }

        return ResponseEntity.ok(response);
    }

    /**
     * Get conversation with a user
     */
    @GetMapping("/api/messenger/conversation/user/{userId}")
    public ResponseEntity<Map<String, Object>> getConversationWithUser(@PathVariable Long userId, HttpSession session) {
        Long organizationId = (Long) session.getAttribute("organizationId");
        String accountType = (String) session.getAttribute("accountType");

        Map<String, Object> response = new HashMap<>();

        if (organizationId == null || !"ORGANIZATION".equals(accountType)) {
            response.put("success", false);
            response.put("message", "Unauthorized");
            return ResponseEntity.ok(response);
        }

        Organization organization = organizationRepository.findById(organizationId).orElse(null);
        if (organization == null) {
            response.put("success", false);
            response.put("message", "Organization not found");
            return ResponseEntity.ok(response);
        }

        if (organization.getUser() == null) {
            response.put("success", false);
            response.put("message", "Organization user not found");
            return ResponseEntity.ok(response);
        }

        User user = userRepository.findById(userId).orElse(null);
        if (user == null) {
            response.put("success", false);
            response.put("message", "User not found");
            return ResponseEntity.ok(response);
        }

        try {
            List<Message> messages = messageService.getConversation(organization.getUser(), user);
            messageService.markMessagesAsRead(organization.getUser(), user);

            List<Map<String, Object>> formattedMessages = new ArrayList<>();
            for (Message msg : messages) {
                Map<String, Object> msgData = new HashMap<>();
                msgData.put("id", msg.getId());
                msgData.put("content", msg.getContent());
                msgData.put("isSender", msg.getSender().getId().equals(organization.getUser().getId()));
                msgData.put("createdAt", msg.getCreatedAt());
                formattedMessages.add(msgData);
            }

            Map<String, Object> contact = new HashMap<>();
            contact.put("id", user.getId());
            contact.put("name", user.getName());

            response.put("success", true);
            response.put("messages", formattedMessages);
            response.put("contact", contact);

        } catch (Exception e) {
            System.err.println("❌ Error loading conversation: " + e.getMessage());
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "Error loading conversation");
        }

        return ResponseEntity.ok(response);
    }

    /**
     * Get conversation with another organization
     */
    @GetMapping("/api/messenger/conversation/org/{otherOrgId}")
    public ResponseEntity<Map<String, Object>> getConversationWithOrg(@PathVariable Long otherOrgId, HttpSession session) {
        Long organizationId = (Long) session.getAttribute("organizationId");
        String accountType = (String) session.getAttribute("accountType");

        Map<String, Object> response = new HashMap<>();

        if (organizationId == null || !"ORGANIZATION".equals(accountType)) {
            response.put("success", false);
            response.put("message", "Unauthorized");
            return ResponseEntity.ok(response);
        }

        Organization organization = organizationRepository.findById(organizationId).orElse(null);
        if (organization == null) {
            response.put("success", false);
            response.put("message", "Organization not found");
            return ResponseEntity.ok(response);
        }

        if (organization.getUser() == null) {
            response.put("success", false);
            response.put("message", "Organization user not found");
            return ResponseEntity.ok(response);
        }

        Organization otherOrg = organizationRepository.findById(otherOrgId).orElse(null);
        if (otherOrg == null) {
            response.put("success", false);
            response.put("message", "Organization not found");
            return ResponseEntity.ok(response);
        }

        if (otherOrg.getUser() == null) {
            response.put("success", false);
            response.put("message", "Other organization user not found");
            return ResponseEntity.ok(response);
        }

        try {
            List<Message> messages = messageService.getConversation(organization.getUser(), otherOrg.getUser());
            messageService.markMessagesAsRead(organization.getUser(), otherOrg.getUser());

            List<Map<String, Object>> formattedMessages = new ArrayList<>();
            for (Message msg : messages) {
                Map<String, Object> msgData = new HashMap<>();
                msgData.put("id", msg.getId());
                msgData.put("content", msg.getContent());
                msgData.put("isSender", msg.getSender().getId().equals(organization.getUser().getId()));
                msgData.put("createdAt", msg.getCreatedAt());
                formattedMessages.add(msgData);
            }

            Map<String, Object> contact = new HashMap<>();
            contact.put("id", otherOrg.getId());
            contact.put("name", otherOrg.getOrganizationName());

            response.put("success", true);
            response.put("messages", formattedMessages);
            response.put("contact", contact);

        } catch (Exception e) {
            System.err.println("❌ Error loading organization conversation: " + e.getMessage());
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "Error loading conversation");
        }

        return ResponseEntity.ok(response);
    }

    /**
     * Get organization internal group messages
     */
    @GetMapping("/api/messenger/group/{orgId}")
    public ResponseEntity<Map<String, Object>> getGroupMessages(@PathVariable Long orgId, HttpSession session) {
        Long organizationId = (Long) session.getAttribute("organizationId");
        String accountType = (String) session.getAttribute("accountType");

        Map<String, Object> response = new HashMap<>();

        if (organizationId == null || !"ORGANIZATION".equals(accountType) || !organizationId.equals(orgId)) {
            response.put("success", false);
            response.put("message", "Unauthorized");
            return ResponseEntity.ok(response);
        }

        Organization organization = organizationRepository.findById(organizationId).orElse(null);
        if (organization == null) {
            response.put("success", false);
            response.put("message", "Organization not found");
            return ResponseEntity.ok(response);
        }

        try {
            // TODO: Implement group message repository and fetch group messages
            // For now, returning empty messages
            List<Map<String, Object>> formattedMessages = new ArrayList<>();

            response.put("success", true);
            response.put("messages", formattedMessages);
            response.put("members", 0); // TODO: Get actual member count

        } catch (Exception e) {
            System.err.println("❌ Error loading group messages: " + e.getMessage());
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "Error loading group messages");
        }

        return ResponseEntity.ok(response);
    }

    /**
     * Send message to user
     */
    @PostMapping("/api/messenger/send/user")
    public ResponseEntity<Map<String, Object>> sendMessageToUser(@RequestBody Map<String, Object> payload, HttpSession session) {
        Long organizationId = (Long) session.getAttribute("organizationId");
        String accountType = (String) session.getAttribute("accountType");

        Map<String, Object> response = new HashMap<>();

        if (organizationId == null || !"ORGANIZATION".equals(accountType)) {
            response.put("success", false);
            response.put("message", "Unauthorized");
            return ResponseEntity.ok(response);
        }

        Organization organization = organizationRepository.findById(organizationId).orElse(null);
        if (organization == null) {
            response.put("success", false);
            response.put("message", "Organization not found");
            return ResponseEntity.ok(response);
        }

        if (organization.getUser() == null) {
            response.put("success", false);
            response.put("message", "Organization user not found");
            return ResponseEntity.ok(response);
        }

        try {
            Long receiverId = Long.valueOf(payload.get("receiverId").toString());
            String content = payload.get("content").toString();

            User receiver = userRepository.findById(receiverId).orElse(null);
            if (receiver == null) {
                response.put("success", false);
                response.put("message", "Receiver not found");
                return ResponseEntity.ok(response);
            }

            messageService.sendMessage(organization.getUser(), receiver, content, "TEXT");

            response.put("success", true);
            response.put("message", "Message sent successfully");

        } catch (Exception e) {
            System.err.println("❌ Error sending message: " + e.getMessage());
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "Error sending message");
        }

        return ResponseEntity.ok(response);
    }

    /**
     * Send message to organization
     */
    @PostMapping("/api/messenger/send/org")
    public ResponseEntity<Map<String, Object>> sendMessageToOrg(@RequestBody Map<String, Object> payload, HttpSession session) {
        Long organizationId = (Long) session.getAttribute("organizationId");
        String accountType = (String) session.getAttribute("accountType");

        Map<String, Object> response = new HashMap<>();

        if (organizationId == null || !"ORGANIZATION".equals(accountType)) {
            response.put("success", false);
            response.put("message", "Unauthorized");
            return ResponseEntity.ok(response);
        }

        Organization organization = organizationRepository.findById(organizationId).orElse(null);
        if (organization == null) {
            response.put("success", false);
            response.put("message", "Organization not found");
            return ResponseEntity.ok(response);
        }

        if (organization.getUser() == null) {
            response.put("success", false);
            response.put("message", "Organization user not found");
            return ResponseEntity.ok(response);
        }

        try {
            Long receiverOrgId = Long.valueOf(payload.get("receiverId").toString());
            String content = payload.get("content").toString();

            Organization receiverOrg = organizationRepository.findById(receiverOrgId).orElse(null);
            if (receiverOrg == null) {
                response.put("success", false);
                response.put("message", "Receiver organization not found");
                return ResponseEntity.ok(response);
            }

            if (receiverOrg.getUser() == null) {
                response.put("success", false);
                response.put("message", "Receiver organization user not found");
                return ResponseEntity.ok(response);
            }

            messageService.sendMessage(organization.getUser(), receiverOrg.getUser(), content, "TEXT");

            response.put("success", true);
            response.put("message", "Message sent successfully");

        } catch (Exception e) {
            System.err.println("❌ Error sending message to organization: " + e.getMessage());
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "Error sending message");
        }

        return ResponseEntity.ok(response);
    }

    /**
     * Send message to organization group
     */
    @PostMapping("/api/messenger/send/group")
    public ResponseEntity<Map<String, Object>> sendGroupMessage(@RequestBody Map<String, Object> payload, HttpSession session) {
        Long organizationId = (Long) session.getAttribute("organizationId");
        String accountType = (String) session.getAttribute("accountType");

        Map<String, Object> response = new HashMap<>();

        if (organizationId == null || !"ORGANIZATION".equals(accountType)) {
            response.put("success", false);
            response.put("message", "Unauthorized");
            return ResponseEntity.ok(response);
        }

        Organization organization = organizationRepository.findById(organizationId).orElse(null);
        if (organization == null) {
            response.put("success", false);
            response.put("message", "Organization not found");
            return ResponseEntity.ok(response);
        }

        try {
            String content = payload.get("content").toString();

            // TODO: Implement group message sending
            // For now, returning success without actually saving
            response.put("success", true);
            response.put("message", "Group message sent successfully");

        } catch (Exception e) {
            System.err.println("❌ Error sending group message: " + e.getMessage());
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "Error sending group message");
        }

        return ResponseEntity.ok(response);
    }

    /**
     * Search users and organizations
     */
    @GetMapping("/api/messenger/search")
    public ResponseEntity<Map<String, Object>> searchContacts(@RequestParam(required = false) String query, HttpSession session) {
        Long organizationId = (Long) session.getAttribute("organizationId");
        String accountType = (String) session.getAttribute("accountType");

        Map<String, Object> response = new HashMap<>();

        if (organizationId == null || !"ORGANIZATION".equals(accountType)) {
            response.put("success", false);
            response.put("message", "Unauthorized");
            return ResponseEntity.ok(response);
        }

        Organization organization = organizationRepository.findById(organizationId).orElse(null);
        if (organization == null) {
            response.put("success", false);
            response.put("message", "Organization not found");
            return ResponseEntity.ok(response);
        }

        try {
            List<Map<String, Object>> users = new ArrayList<>();
            List<Map<String, Object>> organizations = new ArrayList<>();

            // Search users
            List<User> allUsers = userRepository.findAll();
            for (User user : allUsers) {
                if (user.getRole() == User.UserRole.USER) {
                    if (query == null || query.isEmpty()
                            || user.getName().toLowerCase().contains(query.toLowerCase())
                            || user.getEmail().toLowerCase().contains(query.toLowerCase())) {

                        Map<String, Object> userData = new HashMap<>();
                        userData.put("id", user.getId());
                        userData.put("name", user.getName());
                        userData.put("email", user.getEmail());
                        users.add(userData);

                        if (users.size() >= 15) {
                            break;
                        }
                    }
                }
            }

            // Search connected organizations
            // TODO: Implement organization connection filtering
            List<Organization> allOrgs = organizationRepository.findAll();
            for (Organization org : allOrgs) {
                if (!org.getId().equals(organizationId)) {
                    if (query == null || query.isEmpty()
                            || org.getOrganizationName().toLowerCase().contains(query.toLowerCase())) {

                        Map<String, Object> orgData = new HashMap<>();
                        orgData.put("id", org.getId());
                        orgData.put("name", org.getOrganizationName());
                        orgData.put("type", org.getOrganizationType());
                        organizations.add(orgData);

                        if (organizations.size() >= 10) {
                            break;
                        }
                    }
                }
            }

            response.put("success", true);
            response.put("users", users);
            response.put("organizations", organizations);

        } catch (Exception e) {
            System.err.println("❌ Error searching contacts: " + e.getMessage());
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "Error searching contacts");
        }

        return ResponseEntity.ok(response);
    }

    /**
     * Organization Events Page
     */
    @GetMapping("/events")
    public String organizationEvents(HttpSession session, Model model) {
        Long organizationId = (Long) session.getAttribute("organizationId");
        String accountType = (String) session.getAttribute("accountType");

        if (organizationId == null || !"ORGANIZATION".equals(accountType)) {
            return "redirect:/login";
        }

        Organization organization = organizationRepository.findById(organizationId).orElse(null);
        if (organization == null) {
            return "redirect:/login";
        }

        System.out.println("📅 ORGANIZATION EVENTS - Loading events for: " + organization.getOrganizationName());

        model.addAttribute("organization", organization);
        model.addAttribute("notificationCount", 0);
        model.addAttribute("currentPage", "events");

        return "organization/Organization_Events";
    }

    /**
     * Organization Members Page
     */
    @GetMapping("/members")
    public String members(HttpSession session, Model model) {
        Long organizationId = (Long) session.getAttribute("organizationId");
        String accountType = (String) session.getAttribute("accountType");

        if (organizationId == null || !"ORGANIZATION".equals(accountType)) {
            return "redirect:/login";
        }

        Organization organization = organizationRepository.findById(organizationId).orElse(null);
        if (organization == null) {
            return "redirect:/login";
        }

        System.out.println("👥 ORGANIZATION MEMBERS - Loading members for: " + organization.getOrganizationName());

        model.addAttribute("organization", organization);
        model.addAttribute("notificationCount", 0);
        model.addAttribute("currentPage", "members");

        return "organization/Organization_Members";
    }

    /**
     * Organization Donors Page
     */
    @GetMapping("/donors")
    public String donors(HttpSession session, Model model) {
        Long organizationId = (Long) session.getAttribute("organizationId");
        String accountType = (String) session.getAttribute("accountType");

        if (organizationId == null || !"ORGANIZATION".equals(accountType)) {
            return "redirect:/login";
        }

        Organization organization = organizationRepository.findById(organizationId).orElse(null);
        if (organization == null) {
            return "redirect:/login";
        }

        System.out.println("🩸 ORGANIZATION DONORS - Loading donors for: " + organization.getOrganizationName());

        model.addAttribute("organization", organization);
        model.addAttribute("notificationCount", 0);
        model.addAttribute("currentPage", "donors");

        return "organization/Organization_Donors";
    }

    /**
     * Get Donors - API
     */
    @GetMapping("/api/donors")
    public ResponseEntity<?> getDonors(
            HttpSession session,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String bloodGroup,
            @RequestParam(required = false) String district,
            @RequestParam(required = false) String availabilityStatus,
            @RequestParam(required = false) Boolean isVerified,
            @RequestParam(required = false) Boolean isActive) {

        Long organizationId = (Long) session.getAttribute("organizationId");
        if (organizationId == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
        }

        try {
            List<OrganizationDonor> donors;

            if (search != null && !search.trim().isEmpty()) {
                donors = organizationDonorRepository.searchDonors(organizationId, search);
            } else if (bloodGroup != null || district != null || availabilityStatus != null
                    || isVerified != null || isActive != null) {
                donors = organizationDonorRepository.searchWithFilters(
                        organizationId,
                        bloodGroup,
                        district,
                        availabilityStatus,
                        isVerified,
                        isActive);
            } else {
                donors = organizationDonorRepository.findByOrganizationIdOrderByRegisteredAtDesc(organizationId);
            }

            return ResponseEntity.ok(donors);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("error", "Failed to fetch donors"));
        }
    }

    /**
     * Register Donor - API
     */
    @PostMapping("/api/donors")
    public ResponseEntity<?> registerDonor(HttpSession session, @RequestBody OrganizationDonor donor) {
        Long organizationId = (Long) session.getAttribute("organizationId");
        if (organizationId == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
        }

        try {
            // Check if phone number already exists
            if (organizationDonorRepository.existsByPhoneNumber(donor.getPhoneNumber())) {
                return ResponseEntity.badRequest().body(Map.of("error", "Phone number already registered"));
            }

            // Generate donor ID
            String donorId = "ORG-" + organizationId + "-" + System.currentTimeMillis();
            donor.setDonorId(donorId);
            donor.setOrganizationId(organizationId);

            OrganizationDonor savedDonor = organizationDonorRepository.save(donor);

            System.out.println("✅ DONOR REGISTERED - ID: " + donorId + ", Name: " + donor.getFullName());

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Donor registered successfully",
                    "donor", savedDonor));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("error", "Failed to register donor"));
        }
    }

    /**
     * Get Donor Statistics - API
     */
    @GetMapping("/api/donors/statistics")
    public ResponseEntity<?> getDonorStatistics(HttpSession session) {
        Long organizationId = (Long) session.getAttribute("organizationId");
        if (organizationId == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
        }

        try {
            Map<String, Object> stats = new HashMap<>();

            // Total counts
            stats.put("totalDonors", organizationDonorRepository.countByOrganizationId(organizationId));
            stats.put("activeDonors", organizationDonorRepository.countByOrganizationIdAndIsActiveTrue(organizationId));
            stats.put("verifiedDonors",
                    organizationDonorRepository.countByOrganizationIdAndIsVerifiedTrue(organizationId));

            // Total donations
            Long totalDonations = organizationDonorRepository.getTotalDonationsCount(organizationId);
            stats.put("totalDonations", totalDonations != null ? totalDonations : 0);

            // Blood group counts
            Map<String, Long> bloodGroupCounts = new HashMap<>();
            String[] bloodGroups = {"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"};
            for (String bg : bloodGroups) {
                bloodGroupCounts.put(bg, organizationDonorRepository.countByOrganizationIdAndBloodGroup(organizationId, bg));
            }
            stats.put("bloodGroupCounts", bloodGroupCounts);

            // Available donors
            List<OrganizationDonor> availableDonors = organizationDonorRepository.findAvailableDonors(organizationId);
            stats.put("availableDonors", availableDonors.size());

            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("error", "Failed to fetch statistics"));
        }
    }

    /**
     * Update Donor - API
     */
    @PostMapping("/api/donors/{id}/update")
    public ResponseEntity<?> updateDonor(
            HttpSession session,
            @PathVariable Long id,
            @RequestBody OrganizationDonor updatedDonor) {

        Long organizationId = (Long) session.getAttribute("organizationId");
        if (organizationId == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
        }

        try {
            OrganizationDonor donor = organizationDonorRepository.findById(id).orElse(null);
            if (donor == null || !donor.getOrganizationId().equals(organizationId)) {
                return ResponseEntity.status(404).body(Map.of("error", "Donor not found"));
            }

            // Update fields
            donor.setFullName(updatedDonor.getFullName());
            donor.setPhoneNumber(updatedDonor.getPhoneNumber());
            donor.setEmail(updatedDonor.getEmail());
            donor.setDateOfBirth(updatedDonor.getDateOfBirth());
            donor.setGender(updatedDonor.getGender());
            donor.setBloodGroup(updatedDonor.getBloodGroup());
            donor.setDistrict(updatedDonor.getDistrict());
            donor.setThana(updatedDonor.getThana());
            donor.setAddress(updatedDonor.getAddress());
            donor.setWeight(updatedDonor.getWeight());
            donor.setHealthConditions(updatedDonor.getHealthConditions());
            donor.setAvailabilityStatus(updatedDonor.getAvailabilityStatus());
            donor.setAvailableFromDate(updatedDonor.getAvailableFromDate());
            donor.setOccupation(updatedDonor.getOccupation());
            donor.setEmergencyContactName(updatedDonor.getEmergencyContactName());
            donor.setEmergencyContactPhone(updatedDonor.getEmergencyContactPhone());

            organizationDonorRepository.save(donor);

            return ResponseEntity.ok(Map.of("success", true, "message", "Donor updated successfully"));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("error", "Failed to update donor"));
        }
    }

    /**
     * Delete Donor - API
     */
    @PostMapping("/api/donors/{id}/delete")
    public ResponseEntity<?> deleteDonor(HttpSession session, @PathVariable Long id) {
        Long organizationId = (Long) session.getAttribute("organizationId");
        if (organizationId == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
        }

        try {
            OrganizationDonor donor = organizationDonorRepository.findById(id).orElse(null);
            if (donor == null || !donor.getOrganizationId().equals(organizationId)) {
                return ResponseEntity.status(404).body(Map.of("error", "Donor not found"));
            }

            organizationDonorRepository.delete(donor);

            return ResponseEntity.ok(Map.of("success", true, "message", "Donor deleted successfully"));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("error", "Failed to delete donor"));
        }
    }

    /**
     * Blood Requests Page
     */
    @GetMapping("/blood-requests")
    public String bloodRequestsPage(HttpSession session, Model model) {
        Long organizationId = (Long) session.getAttribute("organizationId");
        String accountType = (String) session.getAttribute("accountType");

        if (organizationId == null || !"ORGANIZATION".equals(accountType)) {
            return "redirect:/login";
        }

        Organization organization = organizationRepository.findById(organizationId).orElse(null);
        if (organization == null) {
            return "redirect:/login";
        }

        System.out.println("🩸 ORGANIZATION BLOOD REQUESTS - Loading for: " + organization.getOrganizationName());

        model.addAttribute("organization", organization);
        model.addAttribute("notificationCount", 0);
        model.addAttribute("currentPage", "blood-requests");

        return "organization/Organization_Blood_Requests";
    }

    /**
     * Get Blood Requests Statistics - API
     */
    @GetMapping("/api/blood-requests/statistics")
    public ResponseEntity<?> getBloodRequestStatistics(HttpSession session) {
        Long organizationId = (Long) session.getAttribute("organizationId");
        if (organizationId == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
        }

        try {
            List<BloodRequest> allRequests = bloodRequestRepository.findAll();

            Map<String, Object> stats = new HashMap<>();
            stats.put("total", allRequests.size());
            stats.put("pending", allRequests.stream()
                    .filter(r -> r.getStatus() == BloodRequest.RequestStatus.PENDING).count());
            stats.put("urgent", allRequests.stream()
                    .filter(r -> r.getIsUrgent()).count());
            stats.put("myOrganization", allRequests.stream()
                    .filter(r -> r.getOrganization() != null && r.getOrganization().getId().equals(organizationId)).count());

            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("error", "Failed to load statistics"));
        }
    }

    /**
     * Get All Blood Requests - API
     */
    @GetMapping("/api/blood-requests")
    public ResponseEntity<?> getAllBloodRequests(HttpSession session) {
        Long organizationId = (Long) session.getAttribute("organizationId");
        if (organizationId == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
        }

        try {
            List<BloodRequest> allRequests = bloodRequestRepository.findAll();

            // Transform to include source information
            List<Map<String, Object>> transformedRequests = new ArrayList<>();
            for (BloodRequest request : allRequests) {
                Map<String, Object> reqMap = new HashMap<>();
                reqMap.put("id", request.getId());
                reqMap.put("patientName", request.getPatientName());
                reqMap.put("age", request.getPatientAge());
                reqMap.put("gender", request.getPatientGender());
                reqMap.put("bloodGroup", request.getBloodGroup());
                reqMap.put("unitsRequired", request.getUnitsRequired());
                reqMap.put("priority", request.getIsUrgent() ? "URGENT" : "NORMAL");
                reqMap.put("district", request.getCity() != null ? request.getCity() : request.getLocation());
                reqMap.put("thana", request.getArea() != null ? request.getArea() : "-");
                reqMap.put("hospitalName", request.getHospitalName());
                reqMap.put("address", request.getHospitalAddress());
                reqMap.put("contactPerson", request.getPatientName());
                reqMap.put("contactNumber", request.getContactNumber());
                reqMap.put("reason", request.getReason());
                reqMap.put("neededBy", request.getNeededDate());
                reqMap.put("createdAt", request.getCreatedAt());
                reqMap.put("status", request.getStatus().toString());

                // Determine source
                if (request.getHospital() != null) {
                    reqMap.put("source", "HOSPITAL");
                    reqMap.put("sourceId", request.getHospital().getId());
                    reqMap.put("sourceName", request.getHospital().getName());
                } else if (request.getUser() != null) {
                    reqMap.put("source", "USER");
                    reqMap.put("sourceId", request.getUser().getId());
                    reqMap.put("sourceName", request.getUser().getName());
                } else if (request.getOrganization() != null) {
                    reqMap.put("source", "ORGANIZATION");
                    reqMap.put("sourceId", request.getOrganization().getId());
                    reqMap.put("sourceName", request.getOrganization().getOrganizationName());
                } else {
                    reqMap.put("source", "UNKNOWN");
                    reqMap.put("sourceId", null);
                    reqMap.put("sourceName", "Unknown");
                }
                transformedRequests.add(reqMap);
            }

            return ResponseEntity.ok(transformedRequests);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("error", "Failed to load blood requests"));
        }
    }

    /**
     * Create Blood Request - API
     */
    @PostMapping("/api/blood-requests")
    public ResponseEntity<?> createBloodRequest(HttpSession session, @RequestBody BloodRequest request) {
        Long organizationId = (Long) session.getAttribute("organizationId");
        if (organizationId == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
        }

        try {
            Organization organization = organizationRepository.findById(organizationId).orElse(null);
            if (organization == null) {
                return ResponseEntity.status(404).body(Map.of("error", "Organization not found"));
            }

            // Set organization relationship
            request.setOrganization(organization);

            // Set default values
            if (request.getStatus() == null) {
                request.setStatus(BloodRequest.RequestStatus.PENDING);
            }
            if (request.getPrivacy() == null) {
                request.setPrivacy("PUBLIC");
            }

            // Set location fields from district/thana if provided
            if (request.getCity() == null && request.getLocation() != null) {
                request.setCity(request.getLocation());
            }

            BloodRequest savedRequest = bloodRequestRepository.save(request);

            System.out.println("✅ Blood request created by organization: " + organization.getOrganizationName());

            return ResponseEntity.ok(savedRequest);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("error", "Failed to create blood request: " + e.getMessage()));
        }
    }

    /**
     * Organization Campaigns Page
     */
    @GetMapping("/campaigns")
    public String campaigns(HttpSession session, Model model) {
        Long organizationId = (Long) session.getAttribute("organizationId");
        String accountType = (String) session.getAttribute("accountType");

        if (organizationId == null || !"ORGANIZATION".equals(accountType)) {
            return "redirect:/login";
        }

        Organization organization = organizationRepository.findById(organizationId).orElse(null);
        if (organization == null) {
            return "redirect:/login";
        }

        System.out.println("🎯 ORGANIZATION CAMPAIGNS - Loading campaigns for: " + organization.getOrganizationName());

        model.addAttribute("organization", organization);
        model.addAttribute("notificationCount", 0);
        model.addAttribute("currentPage", "campaigns");

        return "organization/Organization_Campaigns";
    }

    /**
     * Get All Organization Campaigns (with filters)
     */
    @GetMapping("/api/campaigns")
    public ResponseEntity<?> getCampaigns(
            HttpSession session,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String search) {

        try {
            Long organizationId = (Long) session.getAttribute("organizationId");

            if (organizationId == null) {
                return ResponseEntity.status(401)
                        .body(Map.of("success", false, "message", "Unauthorized"));
            }

            Organization organization = organizationRepository.findById(organizationId).orElse(null);
            if (organization == null) {
                return ResponseEntity.status(404)
                        .body(Map.of("success", false, "message", "Organization not found"));
            }

            System.out.println("📊 Fetching campaigns for organization: " + organization.getOrganizationName());

            // Fetch campaigns based on filters
            List<Campaign> campaigns;

            if (search != null && !search.isEmpty()) {
                campaigns = campaignRepository.searchOrganizationCampaigns(organizationId, search);
            } else if (status != null && !status.isEmpty()) {
                campaigns = campaignRepository.findByOrganizationIdAndStatusOrderByCampaignDateDesc(organizationId, status);
            } else {
                campaigns = campaignRepository.findByOrganizationIdOrderByCampaignDateDesc(organizationId);
            }

            // Calculate statistics
            long totalCampaigns = campaignRepository.countByOrganizationId(organizationId);
            long upcomingCount = campaignRepository.countByOrganizationIdAndStatus(organizationId, "UPCOMING");
            long ongoingCount = campaignRepository.countByOrganizationIdAndStatus(organizationId, "ONGOING");
            long completedCount = campaignRepository.countByOrganizationIdAndStatus(organizationId, "COMPLETED");
            Integer totalDonors = campaignRepository.getTotalDonorsFromOrganizationCampaigns(organizationId);
            Integer totalUnits = campaignRepository.getTotalUnitsFromOrganizationCampaigns(organizationId);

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
            return ResponseEntity.status(500)
                    .body(Map.of("success", false, "message", "Error fetching campaigns"));
        }
    }

    /**
     * Create New Campaign
     */
    @PostMapping("/api/campaigns")
    public ResponseEntity<?> createCampaign(@RequestBody Campaign campaign, HttpSession session) {
        try {
            Long organizationId = (Long) session.getAttribute("organizationId");

            if (organizationId == null) {
                return ResponseEntity.status(401)
                        .body(Map.of("success", false, "message", "Unauthorized"));
            }

            Organization organization = organizationRepository.findById(organizationId).orElse(null);
            if (organization == null) {
                return ResponseEntity.status(404)
                        .body(Map.of("success", false, "message", "Organization not found"));
            }

            // Set organization ID
            campaign.setOrganizationId(organizationId);
            campaign.setCreatedBy(organization.getOrganizationName());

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

            // Save campaign
            Campaign savedCampaign = campaignRepository.save(campaign);

            System.out.println("✅ Campaign created: " + savedCampaign.getCampaignName()
                    + " by " + organization.getOrganizationName());

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Campaign created successfully",
                    "campaign", savedCampaign
            ));

        } catch (Exception e) {
            System.err.println("❌ Error creating campaign: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500)
                    .body(Map.of("success", false, "message", "Error creating campaign: " + e.getMessage()));
        }
    }

    /**
     * Delete Campaign
     */
    @PostMapping("/api/campaigns/{id}/delete")
    public ResponseEntity<?> deleteCampaign(@PathVariable Long id, HttpSession session) {
        try {
            Long organizationId = (Long) session.getAttribute("organizationId");

            if (organizationId == null) {
                return ResponseEntity.status(401)
                        .body(Map.of("success", false, "message", "Unauthorized"));
            }

            Campaign campaign = campaignRepository.findById(id).orElse(null);
            if (campaign == null) {
                return ResponseEntity.status(404)
                        .body(Map.of("success", false, "message", "Campaign not found"));
            }

            // Check if campaign belongs to this organization
            if (!organizationId.equals(campaign.getOrganizationId())) {
                return ResponseEntity.status(403)
                        .body(Map.of("success", false, "message", "Access denied"));
            }

            campaignRepository.deleteById(id);

            System.out.println("🗑️ Campaign deleted: " + campaign.getCampaignName());

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Campaign deleted successfully"
            ));

        } catch (Exception e) {
            System.err.println("❌ Error deleting campaign: " + e.getMessage());
            return ResponseEntity.status(500)
                    .body(Map.of("success", false, "message", "Error deleting campaign"));
        }
    }

    /**
     * Find Blood Donors Page
     */
    @GetMapping("/find-blood")
    public String findBloodPage(HttpSession session, Model model) {
        Long organizationId = (Long) session.getAttribute("organizationId");
        String accountType = (String) session.getAttribute("accountType");

        if (organizationId == null || !"ORGANIZATION".equals(accountType)) {
            return "redirect:/login";
        }

        Organization organization = organizationRepository.findById(organizationId).orElse(null);
        if (organization == null) {
            return "redirect:/login";
        }

        System.out.println("🔍 ORGANIZATION FIND BLOOD - Loading for: " + organization.getOrganizationName());

        model.addAttribute("organization", organization);
        model.addAttribute("notificationCount", 0);
        model.addAttribute("currentPage", "find-blood");

        return "organization/find-blood";
    }

    /**
     * Search Donors API (Organization Donors + System Users)
     */
    @GetMapping("/api/search-donors")
    public ResponseEntity<Map<String, Object>> searchDonors(
            HttpSession session,
            @RequestParam(required = false) String source,
            @RequestParam(required = false) String bloodGroup,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) Boolean availableOnly) {
        try {
            Long organizationId = (Long) session.getAttribute("organizationId");
            if (organizationId == null) {
                return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
            }

            List<Map<String, Object>> donors = new ArrayList<>();

            // Search System Users (who are registered donors)
            if ("users".equals(source) || "all".equals(source) || source == null) {
                List<User> userDonors = userRepository.findAll().stream()
                        .filter(user -> user.getBloodGroup() != null && !user.getBloodGroup().trim().isEmpty())
                        .filter(user -> bloodGroup == null || bloodGroup.equals("ALL") || bloodGroup.equals(user.getBloodGroup()))
                        .filter(user -> location == null || location.trim().isEmpty()
                        || (user.getAddress() != null && user.getAddress().toLowerCase().contains(location.toLowerCase())))
                        .filter(user -> phone == null || phone.trim().isEmpty()
                        || (user.getPhone() != null && user.getPhone().contains(phone)))
                        .toList();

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
                    donorMap.put("verified", true);
                    donorMap.put("availableToDonate", true);
                    donors.add(donorMap);
                }
            }

            // Search Organization's Own Donors
            if ("organization".equals(source) || "all".equals(source) || source == null) {
                List<OrganizationDonor> orgDonors = organizationDonorRepository.findAll().stream()
                        .filter(donor -> donor.getOrganizationId() != null && donor.getOrganizationId().equals(organizationId))
                        .filter(donor -> bloodGroup == null || bloodGroup.equals("ALL") || bloodGroup.equals(donor.getBloodGroup()))
                        .filter(donor -> location == null || location.trim().isEmpty()
                        || (donor.getAddress() != null && donor.getAddress().toLowerCase().contains(location.toLowerCase()))
                        || (donor.getDistrict() != null && donor.getDistrict().toLowerCase().contains(location.toLowerCase()))
                        || (donor.getThana() != null && donor.getThana().toLowerCase().contains(location.toLowerCase())))
                        .filter(donor -> phone == null || phone.trim().isEmpty()
                        || (donor.getPhoneNumber() != null && donor.getPhoneNumber().contains(phone)))
                        .filter(donor -> !Boolean.TRUE.equals(availableOnly) || "available".equalsIgnoreCase(donor.getAvailabilityStatus()))
                        .toList();

                for (OrganizationDonor donor : orgDonors) {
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
                    donorMap.put("source", "ORGANIZATION");
                    donorMap.put("verified", donor.getIsVerified());
                    donorMap.put("availableToDonate", "available".equalsIgnoreCase(donor.getAvailabilityStatus()));
                    donors.add(donorMap);
                }
            }

            // Sort by availability and verification
            donors.sort((d1, d2) -> {
                boolean available1 = (Boolean) d1.get("availableToDonate");
                boolean available2 = (Boolean) d2.get("availableToDonate");
                if (available1 != available2) {
                    return available1 ? -1 : 1;
                }
                boolean verified1 = (Boolean) d1.get("verified");
                boolean verified2 = (Boolean) d2.get("verified");
                return Boolean.compare(verified2, verified1);
            });

            Map<String, Object> response = new HashMap<>();
            response.put("donors", donors);
            response.put("count", donors.size());
            response.put("success", true);

            System.out.println("🔍 Search completed - Found " + donors.size() + " donors");

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("error", "Failed to search donors", "success", false));
        }
    }

    /**
     * Volunteers Management Page
     */
    @GetMapping("/volunteers")
    public String volunteersPage(HttpSession session, Model model) {
        Long organizationId = (Long) session.getAttribute("organizationId");
        String accountType = (String) session.getAttribute("accountType");

        if (organizationId == null || !"ORGANIZATION".equals(accountType)) {
            return "redirect:/login";
        }

        Organization organization = organizationRepository.findById(organizationId).orElse(null);
        if (organization == null) {
            return "redirect:/login";
        }

        System.out.println("👥 ORGANIZATION VOLUNTEERS - Loading for: " + organization.getOrganizationName());

        model.addAttribute("organization", organization);
        model.addAttribute("notificationCount", 0);
        model.addAttribute("currentPage", "volunteers");

        return "organization/volunteers";
    }

    /**
     * Analytics & Reports Page
     */
    @GetMapping("/analytics")
    public String analyticsPage(HttpSession session, Model model) {
        Long organizationId = (Long) session.getAttribute("organizationId");
        String accountType = (String) session.getAttribute("accountType");

        if (organizationId == null || !"ORGANIZATION".equals(accountType)) {
            return "redirect:/login";
        }

        Organization organization = organizationRepository.findById(organizationId).orElse(null);
        if (organization == null) {
            return "redirect:/login";
        }

        System.out.println("📊 ORGANIZATION ANALYTICS - Loading for: " + organization.getOrganizationName());

        model.addAttribute("organization", organization);
        model.addAttribute("notificationCount", 0);
        model.addAttribute("currentPage", "analytics");

        return "organization/analytics";
    }

    /**
     * Activity History Page
     */
    @GetMapping("/history")
    public String historyPage(HttpSession session, Model model) {
        Long organizationId = (Long) session.getAttribute("organizationId");
        String accountType = (String) session.getAttribute("accountType");

        if (organizationId == null || !"ORGANIZATION".equals(accountType)) {
            return "redirect:/login";
        }

        Organization organization = organizationRepository.findById(organizationId).orElse(null);
        if (organization == null) {
            return "redirect:/login";
        }

        System.out.println("📜 ORGANIZATION HISTORY - Loading for: " + organization.getOrganizationName());

        model.addAttribute("organization", organization);
        model.addAttribute("notificationCount", 0);
        model.addAttribute("currentPage", "history");

        return "organization/history";
    }
}

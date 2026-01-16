package com.LifeSaverBD.BMS.controller;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.LifeSaverBD.BMS.entity.Admin;
import com.LifeSaverBD.BMS.entity.BloodRequest;
import com.LifeSaverBD.BMS.entity.Campaign;
import com.LifeSaverBD.BMS.entity.CampaignEvent;
import com.LifeSaverBD.BMS.entity.Donor;
import com.LifeSaverBD.BMS.entity.Hospital;
import com.LifeSaverBD.BMS.entity.HospitalDonor;
import com.LifeSaverBD.BMS.entity.Organization;
import com.LifeSaverBD.BMS.entity.OrganizationDonor;
import com.LifeSaverBD.BMS.entity.Post;
import com.LifeSaverBD.BMS.entity.User;
import com.LifeSaverBD.BMS.repository.AdminRepository;
import com.LifeSaverBD.BMS.repository.BloodRequestRepository;
import com.LifeSaverBD.BMS.repository.CampaignEventRepository;
import com.LifeSaverBD.BMS.repository.CampaignRepository;
import com.LifeSaverBD.BMS.repository.DonorRepository;
import com.LifeSaverBD.BMS.repository.HospitalDonorRepository;
import com.LifeSaverBD.BMS.repository.HospitalRepository;
import com.LifeSaverBD.BMS.repository.OrganizationDonorRepository;
import com.LifeSaverBD.BMS.repository.OrganizationRepository;
import com.LifeSaverBD.BMS.repository.PostRepository;
import com.LifeSaverBD.BMS.repository.UserRepository;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private HospitalRepository hospitalRepository;

    @Autowired
    private BloodRequestRepository bloodRequestRepository;

    @Autowired
    private CampaignRepository campaignRepository;

    @Autowired
    private CampaignEventRepository campaignEventRepository;

    /**
     * Admin Newsfeed (Super Admin Only Access)
     */
    @GetMapping("/newsfeed")
    public String adminNewsfeed(HttpSession session, Model model) {
        String accountType = (String) session.getAttribute("accountType");
        Long adminId = (Long) session.getAttribute("adminId");
        String adminName = (String) session.getAttribute("adminName");
        String adminEmail = (String) session.getAttribute("adminEmail");

        if (accountType == null || !"SUPER_ADMIN".equals(accountType)) {
            return "redirect:/login";
        }

        // If admin data exists in database, use it
        if (adminId != null && adminRepository.findById(adminId).isPresent()) {
            Admin admin = adminRepository.findById(adminId).get();
            if (!admin.getActive()) {
                return "redirect:/login";
            }
            model.addAttribute("admin", admin);
            model.addAttribute("adminName", admin.getName());
            model.addAttribute("adminEmail", admin.getEmail());
            System.out.println("📰 ADMIN NEWSFEED (DB) - Logged in as: " + admin.getName());
        } else {
            // Use session data for hardcoded admin
            model.addAttribute("adminName", adminName != null ? adminName : "LifeSaverBD");
            model.addAttribute("adminEmail", adminEmail != null ? adminEmail : "superadmin@lifesaverbd.com");
            System.out.println("📰 ADMIN NEWSFEED (Session) - Logged in as: " + adminName);
        }

        model.addAttribute("currentPage", "newsfeed");

        // Fetch all posts from database (newest first)
        List<Post> allPosts = postRepository.findAllByOrderByCreatedAtDesc();
        model.addAttribute("posts", allPosts);

        // Count statistics
        long totalPosts = postRepository.count();
        long urgentPosts = postRepository.findByIsUrgentTrueOrderByCreatedAtDesc().size();
        model.addAttribute("totalPosts", totalPosts);
        model.addAttribute("urgentPosts", urgentPosts);

        System.out.println("📊 Fetched " + allPosts.size() + " posts for admin newsfeed");

        return "admin/newsfeed";
    }

    /**
     * Create Admin Post (Normal or Blood Request)
     */
    @PostMapping("/create-post")
    public ResponseEntity<?> createAdminPost(
            @RequestParam("postType") String postType,
            @RequestParam("content") String content,
            @RequestParam(value = "bloodGroup", required = false) String bloodGroup,
            @RequestParam(value = "location", required = false) String location,
            @RequestParam(value = "contactNumber", required = false) String contactNumber,
            @RequestParam(value = "requiredDate", required = false) String requiredDateStr,
            @RequestParam(value = "unitsNeeded", required = false) Integer unitsNeeded,
            @RequestParam(value = "isUrgent", required = false, defaultValue = "false") Boolean isUrgent,
            HttpSession session) {

        String accountType = (String) session.getAttribute("accountType");
        Long adminId = (Long) session.getAttribute("adminId");

        if (accountType == null || !"SUPER_ADMIN".equals(accountType)) {
            return ResponseEntity.status(403).body("Unauthorized");
        }

        try {
            Post post = new Post();
            post.setContent(content);
            post.setPostType(postType);
            post.setPrivacy("public");

            // Set admin as post author
            if (adminId != null && adminRepository.findById(adminId).isPresent()) {
                Admin admin = adminRepository.findById(adminId).get();
                post.setAdmin(admin);
            }

            // If it's a blood request post, set blood request fields
            if ("urgent".equals(postType)) {
                post.setBloodGroup(bloodGroup);
                post.setLocation(location);
                post.setContactNumber(contactNumber);
                post.setUnitsNeeded(unitsNeeded);
                post.setIsUrgent(isUrgent);

                // Parse required date
                if (requiredDateStr != null && !requiredDateStr.isEmpty()) {
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");
                    LocalDateTime requiredDate = LocalDateTime.parse(requiredDateStr, formatter);
                    post.setRequiredDate(requiredDate);
                }
            }

            postRepository.save(post);
            System.out.println("✅ Admin post created successfully - Type: " + postType);

            return ResponseEntity.ok("Post created successfully");
        } catch (Exception e) {
            System.err.println("❌ Error creating admin post: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body("Error creating post: " + e.getMessage());
        }
    }

    /**
     * Admin Users Management Page
     */
    @GetMapping("/users")
    public String adminUsers(HttpSession session, Model model) {
        String accountType = (String) session.getAttribute("accountType");
        Long adminId = (Long) session.getAttribute("adminId");

        if (accountType == null || !"SUPER_ADMIN".equals(accountType)) {
            return "redirect:/login";
        }

        // Get admin info
        if (adminId != null && adminRepository.findById(adminId).isPresent()) {
            Admin admin = adminRepository.findById(adminId).get();
            model.addAttribute("admin", admin);
            model.addAttribute("adminName", admin.getName());
            model.addAttribute("adminEmail", admin.getEmail());
        } else {
            model.addAttribute("adminName", "LifeSaverBD");
            model.addAttribute("adminEmail", "admin@lifesaverbd.com");
        }

        model.addAttribute("currentPage", "users");

        // Fetch all users
        List<User> allUsers = userRepository.findAll();
        model.addAttribute("users", allUsers);

        // Statistics - using enabled field (since active/isVerified don't exist in User entity)
        long totalUsers = allUsers.size();
        long activeUsers = allUsers.stream().filter(User::isEnabled).count();
        long verifiedUsers = allUsers.stream()
                .filter(u -> u.getIdProofPath() != null && !u.getIdProofPath().isEmpty())
                .count();

        model.addAttribute("totalUsers", totalUsers);
        model.addAttribute("activeUsers", activeUsers);
        model.addAttribute("verifiedUsers", verifiedUsers);

        System.out.println("👥 Admin Users Page - Total Users: " + totalUsers);

        return "admin/users";
    }

    /**
     * Delete User Account (Permanently removes from database)
     */
    @PostMapping("/delete-user")
    public ResponseEntity<?> deleteUser(@RequestParam Long userId, HttpSession session) {
        String accountType = (String) session.getAttribute("accountType");

        // Check if admin is authenticated
        if (accountType == null || !"SUPER_ADMIN".equals(accountType)) {
            return ResponseEntity.status(403).body("Unauthorized access");
        }

        try {
            // Check if user exists
            if (!userRepository.existsById(userId)) {
                return ResponseEntity.status(404).body("User not found");
            }

            // Delete user from database
            userRepository.deleteById(userId);

            System.out.println("🗑️ Admin deleted user with ID: " + userId);

            return ResponseEntity.ok("User account deleted successfully");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Failed to delete user account");
        }
    }

    /**
     * Block/Unblock User Account
     */
    @PostMapping("/toggle-user-status")
    public ResponseEntity<?> toggleUserStatus(@RequestParam Long userId, HttpSession session) {
        String accountType = (String) session.getAttribute("accountType");

        // Check if admin is authenticated
        if (accountType == null || !"SUPER_ADMIN".equals(accountType)) {
            return ResponseEntity.status(403).body("Unauthorized access");
        }

        try {
            User user = userRepository.findById(userId).orElse(null);

            if (user == null) {
                return ResponseEntity.status(404).body("User not found");
            }

            // Toggle enabled status
            user.setEnabled(!user.isEnabled());
            userRepository.save(user);

            String status = user.isEnabled() ? "unblocked" : "blocked";
            System.out.println("🔒 Admin " + status + " user: " + user.getName() + " (ID: " + userId + ")");

            return ResponseEntity.ok("User account " + status + " successfully");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Failed to update user status");
        }
    }

    /**
     * Admin Hospitals Management Page
     */
    @GetMapping("/hospitals")
    public String adminHospitals(HttpSession session, Model model) {
        String accountType = (String) session.getAttribute("accountType");
        Long adminId = (Long) session.getAttribute("adminId");

        if (accountType == null || !"SUPER_ADMIN".equals(accountType)) {
            return "redirect:/login";
        }

        // Set admin info
        if (adminId != null) {
            Admin admin = adminRepository.findById(adminId).orElse(null);
            if (admin != null) {
                model.addAttribute("adminName", admin.getName());
                model.addAttribute("adminEmail", admin.getEmail());
            }
        } else {
            model.addAttribute("adminName", "LifeSaverBD");
            model.addAttribute("adminEmail", "admin@lifesaverbd.com");
        }

        model.addAttribute("currentPage", "hospitals");

        // Fetch all hospitals
        List<Hospital> allHospitals = hospitalRepository.findAll();
        model.addAttribute("hospitals", allHospitals);

        // Statistics
        long totalHospitals = allHospitals.size();
        long activeHospitals = allHospitals.stream().filter(Hospital::isEnabled).count();
        long verifiedHospitals = allHospitals.stream()
                .filter(h -> h.getHospitalLicensePath() != null && !h.getHospitalLicensePath().isEmpty())
                .count();

        model.addAttribute("totalHospitals", totalHospitals);
        model.addAttribute("activeHospitals", activeHospitals);
        model.addAttribute("verifiedHospitals", verifiedHospitals);

        System.out.println("🏥 Admin Hospitals Page - Total Hospitals: " + totalHospitals);

        return "admin/hospitals";
    }

    /**
     * Delete Hospital Account
     */
    @PostMapping("/delete-hospital")
    public ResponseEntity<?> deleteHospital(@RequestParam Long hospitalId, HttpSession session) {
        String accountType = (String) session.getAttribute("accountType");

        if (accountType == null || !"SUPER_ADMIN".equals(accountType)) {
            return ResponseEntity.status(403).body("Unauthorized access");
        }

        try {
            if (!hospitalRepository.existsById(hospitalId)) {
                return ResponseEntity.status(404).body("Hospital not found");
            }

            hospitalRepository.deleteById(hospitalId);
            System.out.println("🗑️ Admin deleted hospital with ID: " + hospitalId);

            return ResponseEntity.ok("Hospital account deleted successfully");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Failed to delete hospital account");
        }
    }

    /**
     * Toggle Hospital Status
     */
    @PostMapping("/toggle-hospital-status")
    public ResponseEntity<?> toggleHospitalStatus(@RequestParam Long hospitalId, HttpSession session) {
        String accountType = (String) session.getAttribute("accountType");

        if (accountType == null || !"SUPER_ADMIN".equals(accountType)) {
            return ResponseEntity.status(403).body("Unauthorized access");
        }

        try {
            Hospital hospital = hospitalRepository.findById(hospitalId).orElse(null);

            if (hospital == null) {
                return ResponseEntity.status(404).body("Hospital not found");
            }

            hospital.setEnabled(!hospital.isEnabled());
            hospitalRepository.save(hospital);

            String status = hospital.isEnabled() ? "unblocked" : "blocked";
            System.out.println("🔒 Admin " + status + " hospital: " + hospital.getHospitalName() + " (ID: " + hospitalId + ")");

            return ResponseEntity.ok("Hospital account " + status + " successfully");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Failed to update hospital status");
        }
    }

    @Autowired
    private OrganizationRepository organizationRepository;

    /**
     * Admin Organizations Management Page
     */
    @GetMapping("/organizations")
    public String adminOrganizations(HttpSession session, Model model) {
        String accountType = (String) session.getAttribute("accountType");
        Long adminId = (Long) session.getAttribute("adminId");

        if (accountType == null || !"SUPER_ADMIN".equals(accountType)) {
            return "redirect:/login";
        }

        // Set admin info
        if (adminId != null) {
            Admin admin = adminRepository.findById(adminId).orElse(null);
            if (admin != null) {
                model.addAttribute("adminName", admin.getName());
                model.addAttribute("adminEmail", admin.getEmail());
            }
        } else {
            model.addAttribute("adminName", "LifeSaverBD");
            model.addAttribute("adminEmail", "admin@lifesaverbd.com");
        }

        model.addAttribute("currentPage", "organizations");

        // Fetch all organizations
        List<Organization> allOrganizations = organizationRepository.findAll();
        model.addAttribute("organizations", allOrganizations);

        // Statistics
        long totalOrganizations = allOrganizations.size();
        long activeOrganizations = allOrganizations.stream().filter(Organization::isEnabled).count();
        long verifiedOrganizations = allOrganizations.stream()
                .filter(o -> o.getIsVerified() != null && o.getIsVerified())
                .count();

        model.addAttribute("totalOrganizations", totalOrganizations);
        model.addAttribute("activeOrganizations", activeOrganizations);
        model.addAttribute("verifiedOrganizations", verifiedOrganizations);

        System.out.println("🏢 Admin Organizations Page - Total Organizations: " + totalOrganizations);

        return "admin/organizations";
    }

    /**
     * Delete Organization Account
     */
    @PostMapping("/delete-organization")
    public ResponseEntity<?> deleteOrganization(@RequestParam Long organizationId, HttpSession session) {
        String accountType = (String) session.getAttribute("accountType");

        if (accountType == null || !"SUPER_ADMIN".equals(accountType)) {
            return ResponseEntity.status(403).body("Unauthorized access");
        }

        try {
            if (!organizationRepository.existsById(organizationId)) {
                return ResponseEntity.status(404).body("Organization not found");
            }

            organizationRepository.deleteById(organizationId);
            System.out.println("🗑️ Admin deleted organization with ID: " + organizationId);

            return ResponseEntity.ok("Organization account deleted successfully");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Failed to delete organization account");
        }
    }

    /**
     * Toggle Organization Status
     */
    @PostMapping("/toggle-organization-status")
    public ResponseEntity<?> toggleOrganizationStatus(@RequestParam Long organizationId, HttpSession session) {
        String accountType = (String) session.getAttribute("accountType");

        if (accountType == null || !"SUPER_ADMIN".equals(accountType)) {
            return ResponseEntity.status(403).body("Unauthorized access");
        }

        try {
            Organization organization = organizationRepository.findById(organizationId).orElse(null);

            if (organization == null) {
                return ResponseEntity.status(404).body("Organization not found");
            }

            organization.setEnabled(!organization.isEnabled());
            organizationRepository.save(organization);

            String status = organization.isEnabled() ? "unblocked" : "blocked";
            System.out.println("🔒 Admin " + status + " organization: " + organization.getOrganizationName() + " (ID: " + organizationId + ")");

            return ResponseEntity.ok("Organization account " + status + " successfully");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Failed to update organization status");
        }
    }

    @Autowired
    private DonorRepository donorRepository;

    @Autowired
    private HospitalDonorRepository hospitalDonorRepository;

    @Autowired
    private OrganizationDonorRepository organizationDonorRepository;

    /**
     * Admin Donors Management Page - Shows System Donors, Hospital Donors, and
     * Organization Donors
     */
    @GetMapping("/donors")
    public String adminDonors(HttpSession session, Model model) {
        String accountType = (String) session.getAttribute("accountType");
        Long adminId = (Long) session.getAttribute("adminId");

        if (accountType == null || !"SUPER_ADMIN".equals(accountType)) {
            return "redirect:/login";
        }

        // Set admin info
        if (adminId != null) {
            Admin admin = adminRepository.findById(adminId).orElse(null);
            if (admin != null) {
                model.addAttribute("adminName", admin.getName());
                model.addAttribute("adminEmail", admin.getEmail());
            }
        } else {
            model.addAttribute("adminName", "LifeSaverBD");
            model.addAttribute("adminEmail", "admin@lifesaverbd.com");
        }

        model.addAttribute("currentPage", "donors");

        // Fetch all donors from different sources
        List<Donor> systemDonors = donorRepository.findAll();
        List<HospitalDonor> hospitalDonors = hospitalDonorRepository.findAll();
        List<OrganizationDonor> organizationDonors = organizationDonorRepository.findAll();

        model.addAttribute("systemDonors", systemDonors);
        model.addAttribute("hospitalDonors", hospitalDonors);
        model.addAttribute("organizationDonors", organizationDonors);

        // Statistics
        long totalSystemDonors = systemDonors.size();
        long totalHospitalDonors = hospitalDonors.size();
        long totalOrganizationDonors = organizationDonors.size();
        long totalDonors = totalSystemDonors + totalHospitalDonors + totalOrganizationDonors;

        // Count active donors (verified and available)
        long activeSystemDonors = systemDonors.stream()
                .filter(d -> d.isVerified() && "available".equalsIgnoreCase(d.getAvailabilityStatus()))
                .count();
        long activeHospitalDonors = hospitalDonors.stream()
                .filter(d -> d.getIsVerified() && "available".equalsIgnoreCase(d.getAvailabilityStatus()))
                .count();
        long activeOrganizationDonors = organizationDonors.stream()
                .filter(d -> d.getIsVerified() && "available".equalsIgnoreCase(d.getAvailabilityStatus()))
                .count();
        long totalActiveDonors = activeSystemDonors + activeHospitalDonors + activeOrganizationDonors;

        // Count verified donors
        long verifiedSystemDonors = systemDonors.stream().filter(Donor::isVerified).count();
        long verifiedHospitalDonors = hospitalDonors.stream().filter(HospitalDonor::getIsVerified).count();
        long verifiedOrganizationDonors = organizationDonors.stream().filter(OrganizationDonor::getIsVerified).count();
        long totalVerifiedDonors = verifiedSystemDonors + verifiedHospitalDonors + verifiedOrganizationDonors;

        model.addAttribute("totalDonors", totalDonors);
        model.addAttribute("totalSystemDonors", totalSystemDonors);
        model.addAttribute("totalHospitalDonors", totalHospitalDonors);
        model.addAttribute("totalOrganizationDonors", totalOrganizationDonors);

        model.addAttribute("totalActiveDonors", totalActiveDonors);
        model.addAttribute("activeSystemDonors", activeSystemDonors);
        model.addAttribute("activeHospitalDonors", activeHospitalDonors);
        model.addAttribute("activeOrganizationDonors", activeOrganizationDonors);

        model.addAttribute("totalVerifiedDonors", totalVerifiedDonors);
        model.addAttribute("verifiedSystemDonors", verifiedSystemDonors);
        model.addAttribute("verifiedHospitalDonors", verifiedHospitalDonors);
        model.addAttribute("verifiedOrganizationDonors", verifiedOrganizationDonors);

        System.out.println("🩸 Admin Donors Page - Total Donors: " + totalDonors + " (System: " + totalSystemDonors
                + ", Hospital: " + totalHospitalDonors + ", Organization: " + totalOrganizationDonors + ")");

        return "admin/donors";
    }

    /**
     * Admin Blood Requests Management Page (Super Admin Only)
     */
    @GetMapping("/blood-requests")
    public String adminBloodRequests(HttpSession session, Model model) {
        String accountType = (String) session.getAttribute("accountType");
        Long adminId = (Long) session.getAttribute("adminId");

        if (accountType == null || !"SUPER_ADMIN".equals(accountType)) {
            return "redirect:/login";
        }

        if (adminId != null && adminRepository.findById(adminId).isPresent()) {
            Admin admin = adminRepository.findById(adminId).get();
            if (!admin.getActive()) {
                return "redirect:/login";
            }
            model.addAttribute("adminName", admin.getName());
            model.addAttribute("adminEmail", admin.getEmail());
        } else {
            model.addAttribute("adminName", session.getAttribute("adminName"));
            model.addAttribute("adminEmail", session.getAttribute("adminEmail"));
        }

        // Fetch all blood requests
        List<BloodRequest> allRequests = bloodRequestRepository.findAll();

        // Filter requests by source
        List<BloodRequest> userRequests = allRequests.stream()
                .filter(request -> request.getUser() != null)
                .sorted((r1, r2) -> r2.getCreatedAt().compareTo(r1.getCreatedAt()))
                .collect(java.util.stream.Collectors.toList());

        List<BloodRequest> hospitalRequests = allRequests.stream()
                .filter(request -> request.getHospital() != null)
                .sorted((r1, r2) -> r2.getCreatedAt().compareTo(r1.getCreatedAt()))
                .collect(java.util.stream.Collectors.toList());

        List<BloodRequest> organizationRequests = allRequests.stream()
                .filter(request -> request.getOrganization() != null)
                .sorted((r1, r2) -> r2.getCreatedAt().compareTo(r1.getCreatedAt()))
                .collect(java.util.stream.Collectors.toList());

        // Calculate overall statistics
        long totalRequests = allRequests.size();
        long pendingRequests = allRequests.stream()
                .filter(r -> r.getStatus() == BloodRequest.RequestStatus.PENDING)
                .count();
        long inProgressRequests = allRequests.stream()
                .filter(r -> r.getStatus() == BloodRequest.RequestStatus.IN_PROGRESS)
                .count();
        long fulfilledRequests = allRequests.stream()
                .filter(r -> r.getStatus() == BloodRequest.RequestStatus.FULFILLED)
                .count();
        long cancelledRequests = allRequests.stream()
                .filter(r -> r.getStatus() == BloodRequest.RequestStatus.CANCELLED)
                .count();
        long urgentRequests = allRequests.stream()
                .filter(BloodRequest::getIsUrgent)
                .count();

        // Calculate statistics per source
        long userPending = userRequests.stream()
                .filter(r -> r.getStatus() == BloodRequest.RequestStatus.PENDING)
                .count();
        long userFulfilled = userRequests.stream()
                .filter(r -> r.getStatus() == BloodRequest.RequestStatus.FULFILLED)
                .count();

        long hospitalPending = hospitalRequests.stream()
                .filter(r -> r.getStatus() == BloodRequest.RequestStatus.PENDING)
                .count();
        long hospitalFulfilled = hospitalRequests.stream()
                .filter(r -> r.getStatus() == BloodRequest.RequestStatus.FULFILLED)
                .count();

        long organizationPending = organizationRequests.stream()
                .filter(r -> r.getStatus() == BloodRequest.RequestStatus.PENDING)
                .count();
        long organizationFulfilled = organizationRequests.stream()
                .filter(r -> r.getStatus() == BloodRequest.RequestStatus.FULFILLED)
                .count();

        // Add data to model
        model.addAttribute("userRequests", userRequests);
        model.addAttribute("hospitalRequests", hospitalRequests);
        model.addAttribute("organizationRequests", organizationRequests);

        model.addAttribute("totalRequests", totalRequests);
        model.addAttribute("pendingRequests", pendingRequests);
        model.addAttribute("inProgressRequests", inProgressRequests);
        model.addAttribute("fulfilledRequests", fulfilledRequests);
        model.addAttribute("cancelledRequests", cancelledRequests);
        model.addAttribute("urgentRequests", urgentRequests);

        model.addAttribute("userRequestsCount", userRequests.size());
        model.addAttribute("hospitalRequestsCount", hospitalRequests.size());
        model.addAttribute("organizationRequestsCount", organizationRequests.size());

        model.addAttribute("userPending", userPending);
        model.addAttribute("userFulfilled", userFulfilled);
        model.addAttribute("hospitalPending", hospitalPending);
        model.addAttribute("hospitalFulfilled", hospitalFulfilled);
        model.addAttribute("organizationPending", organizationPending);
        model.addAttribute("organizationFulfilled", organizationFulfilled);

        System.out.println("🩸 Admin Blood Requests - Total: " + totalRequests + " (User: " + userRequests.size()
                + ", Hospital: " + hospitalRequests.size() + ", Organization: " + organizationRequests.size() + ")");

        return "admin/blood-requests";
    }

    /**
     * Admin Campaigns Management Page (Super Admin Only)
     */
    @GetMapping("/campaigns")
    public String adminCampaigns(HttpSession session, Model model) {
        String accountType = (String) session.getAttribute("accountType");
        Long adminId = (Long) session.getAttribute("adminId");

        if (accountType == null || !"SUPER_ADMIN".equals(accountType)) {
            return "redirect:/login";
        }

        if (adminId != null && adminRepository.findById(adminId).isPresent()) {
            Admin admin = adminRepository.findById(adminId).get();
            if (!admin.getActive()) {
                return "redirect:/login";
            }
            model.addAttribute("adminName", admin.getName());
            model.addAttribute("adminEmail", admin.getEmail());
        } else {
            model.addAttribute("adminName", session.getAttribute("adminName"));
            model.addAttribute("adminEmail", session.getAttribute("adminEmail"));
        }

        // Fetch all campaigns and events
        List<Campaign> allCampaigns = campaignRepository.findAll();
        List<CampaignEvent> allEvents = campaignEventRepository.findAllEventsOrderedByDate();

        // Filter campaigns by source
        List<Campaign> hospitalCampaigns = allCampaigns.stream()
                .filter(c -> c.getHospitalId() != null)
                .sorted((c1, c2) -> c2.getCampaignDate().compareTo(c1.getCampaignDate()))
                .collect(java.util.stream.Collectors.toList());

        List<Campaign> organizationCampaigns = allCampaigns.stream()
                .filter(c -> c.getOrganizationId() != null)
                .sorted((c1, c2) -> c2.getCampaignDate().compareTo(c1.getCampaignDate()))
                .collect(java.util.stream.Collectors.toList());

        // Calculate overall statistics
        long totalCampaigns = allCampaigns.size();
        long upcomingCampaigns = allCampaigns.stream()
                .filter(c -> "UPCOMING".equals(c.getStatus()))
                .count();
        long ongoingCampaigns = allCampaigns.stream()
                .filter(c -> "ONGOING".equals(c.getStatus()))
                .count();
        long completedCampaigns = allCampaigns.stream()
                .filter(c -> "COMPLETED".equals(c.getStatus()))
                .count();
        long totalEvents = allEvents.size();

        // Calculate donors collected
        int totalDonorsCollected = allCampaigns.stream()
                .filter(c -> c.getActualDonors() != null)
                .mapToInt(Campaign::getActualDonors)
                .sum();

        int totalUnitsCollected = allCampaigns.stream()
                .filter(c -> c.getActualUnitsCollected() != null)
                .mapToInt(Campaign::getActualUnitsCollected)
                .sum();

        // Add data to model
        model.addAttribute("hospitalCampaigns", hospitalCampaigns);
        model.addAttribute("organizationCampaigns", organizationCampaigns);
        model.addAttribute("allEvents", allEvents);

        model.addAttribute("totalCampaigns", totalCampaigns);
        model.addAttribute("upcomingCampaigns", upcomingCampaigns);
        model.addAttribute("ongoingCampaigns", ongoingCampaigns);
        model.addAttribute("completedCampaigns", completedCampaigns);
        model.addAttribute("totalEvents", totalEvents);
        model.addAttribute("totalDonorsCollected", totalDonorsCollected);
        model.addAttribute("totalUnitsCollected", totalUnitsCollected);

        model.addAttribute("hospitalCampaignsCount", hospitalCampaigns.size());
        model.addAttribute("organizationCampaignsCount", organizationCampaigns.size());

        System.out.println("📢 Admin Campaigns - Total: " + totalCampaigns + " (Hospital: " + hospitalCampaigns.size()
                + ", Organization: " + organizationCampaigns.size() + ", Events: " + totalEvents + ")");

        return "admin/campaigns";
    }

    /**
     * Admin Events Management Page (Super Admin Only)
     */
    @GetMapping("/events")
    public String adminEvents(HttpSession session, Model model) {
        String accountType = (String) session.getAttribute("accountType");
        Long adminId = (Long) session.getAttribute("adminId");

        if (accountType == null || !"SUPER_ADMIN".equals(accountType)) {
            return "redirect:/login";
        }

        if (adminId != null && adminRepository.findById(adminId).isPresent()) {
            Admin admin = adminRepository.findById(adminId).get();
            if (!admin.getActive()) {
                return "redirect:/login";
            }
            model.addAttribute("adminName", admin.getName());
            model.addAttribute("adminEmail", admin.getEmail());
        } else {
            model.addAttribute("adminName", session.getAttribute("adminName"));
            model.addAttribute("adminEmail", session.getAttribute("adminEmail"));
        }

        // Fetch all events
        List<CampaignEvent> allEvents = campaignEventRepository.findAllEventsOrderedByDate();

        // Filter events by status
        List<CampaignEvent> upcomingEvents = allEvents.stream()
                .filter(e -> "UPCOMING".equals(e.getStatus()))
                .collect(java.util.stream.Collectors.toList());

        List<CampaignEvent> ongoingEvents = allEvents.stream()
                .filter(e -> "ONGOING".equals(e.getStatus()))
                .collect(java.util.stream.Collectors.toList());

        List<CampaignEvent> completedEvents = allEvents.stream()
                .filter(e -> "COMPLETED".equals(e.getStatus()))
                .collect(java.util.stream.Collectors.toList());

        // Filter by event type
        List<CampaignEvent> bloodDonationEvents = allEvents.stream()
                .filter(e -> "BLOOD_DONATION".equals(e.getEventType()))
                .collect(java.util.stream.Collectors.toList());

        List<CampaignEvent> awarenessEvents = allEvents.stream()
                .filter(e -> "AWARENESS".equals(e.getEventType()))
                .collect(java.util.stream.Collectors.toList());

        List<CampaignEvent> healthCampEvents = allEvents.stream()
                .filter(e -> "HEALTH_CAMP".equals(e.getEventType()))
                .collect(java.util.stream.Collectors.toList());

        // Calculate statistics
        long totalEvents = allEvents.size();
        long featuredEvents = allEvents.stream()
                .filter(e -> e.getIsFeatured() != null && e.getIsFeatured())
                .count();

        int totalViews = allEvents.stream()
                .filter(e -> e.getViewsCount() != null)
                .mapToInt(CampaignEvent::getViewsCount)
                .sum();

        int totalExpectedDonors = allEvents.stream()
                .filter(e -> e.getExpectedDonors() != null)
                .mapToInt(CampaignEvent::getExpectedDonors)
                .sum();

        // Add data to model
        model.addAttribute("allEvents", allEvents);
        model.addAttribute("upcomingEvents", upcomingEvents);
        model.addAttribute("ongoingEvents", ongoingEvents);
        model.addAttribute("completedEvents", completedEvents);
        model.addAttribute("bloodDonationEvents", bloodDonationEvents);
        model.addAttribute("awarenessEvents", awarenessEvents);
        model.addAttribute("healthCampEvents", healthCampEvents);

        model.addAttribute("totalEvents", totalEvents);
        model.addAttribute("upcomingCount", upcomingEvents.size());
        model.addAttribute("ongoingCount", ongoingEvents.size());
        model.addAttribute("completedCount", completedEvents.size());
        model.addAttribute("featuredCount", featuredEvents);
        model.addAttribute("totalViews", totalViews);
        model.addAttribute("totalExpectedDonors", totalExpectedDonors);

        System.out.println("📅 Admin Events - Total: " + totalEvents + " (Upcoming: " + upcomingEvents.size()
                + ", Ongoing: " + ongoingEvents.size() + ", Completed: " + completedEvents.size() + ")");

        return "admin/events";
    }

    /**
     * Admin Activity Log Page (Super Admin Only) Shows all system activities,
     * user actions, and admin operations
     */
    @GetMapping("/activity-log")
    public String adminActivityLog(HttpSession session, Model model) {
        String accountType = (String) session.getAttribute("accountType");
        Long adminId = (Long) session.getAttribute("adminId");

        if (accountType == null || !"SUPER_ADMIN".equals(accountType)) {
            return "redirect:/login";
        }

        if (adminId != null && adminRepository.findById(adminId).isPresent()) {
            Admin admin = adminRepository.findById(adminId).get();
            if (!admin.getActive()) {
                return "redirect:/login";
            }
            model.addAttribute("adminName", admin.getName());
            model.addAttribute("adminEmail", admin.getEmail());
        } else {
            model.addAttribute("adminName", session.getAttribute("adminName"));
            model.addAttribute("adminEmail", session.getAttribute("adminEmail"));
        }

        // Generate sample activity log data (will be replaced with real data from database later)
        java.util.List<java.util.Map<String, Object>> activities = new java.util.ArrayList<>();

        // Today's activities
        activities.add(createActivity("USER_REGISTRATION", "New user registered", "John Doe registered as a blood donor",
                "user", "SUCCESS", "just now", "John Doe", "A+", null));
        activities.add(createActivity("BLOOD_REQUEST", "Blood request created", "Urgent blood request for O+ in Dhaka",
                "blood-request", "PENDING", "5 mins ago", "Sarah Khan", "O+", "Dhaka Medical College"));
        activities.add(createActivity("DONATION", "Blood donation completed", "Successful blood donation recorded",
                "donation", "SUCCESS", "15 mins ago", "Ahmed Ali", "B+", "Square Hospital"));
        activities.add(createActivity("POST_CREATED", "New post published", "Admin shared important announcement",
                "post", "SUCCESS", "30 mins ago", "Super Admin", null, null));
        activities.add(createActivity("USER_VERIFIED", "User verification completed", "Donor profile verified by admin",
                "verification", "SUCCESS", "1 hour ago", "Fatima Rahman", "AB-", null));

        // Yesterday's activities
        activities.add(createActivity("CAMPAIGN_CREATED", "Blood donation campaign created", "World Blood Donor Day 2025 campaign launched",
                "campaign", "SUCCESS", "yesterday at 5:30 PM", "Dhaka Medical College", null, "Dhaka Medical College"));
        activities.add(createActivity("EVENT_REGISTERED", "New event registration", "100 donors registered for upcoming camp",
                "event", "SUCCESS", "yesterday at 3:15 PM", "Red Crescent Society", null, "Mirpur Community Center"));
        activities.add(createActivity("USER_LOGIN", "Admin login", "Super admin logged into the system",
                "login", "SUCCESS", "yesterday at 2:00 PM", "Super Admin", null, null));
        activities.add(createActivity("BLOOD_REQUEST", "Emergency blood request", "Critical patient needs AB+ blood urgently",
                "blood-request", "FULFILLED", "yesterday at 11:30 AM", "Chittagong Medical College", "AB+", "CMC Hospital"));
        activities.add(createActivity("DONOR_UPDATED", "Donor profile updated", "Donor updated contact information",
                "update", "SUCCESS", "yesterday at 10:00 AM", "Mehedi Hasan", "A-", null));

        // This week's activities
        activities.add(createActivity("HOSPITAL_REGISTERED", "New hospital registered", "Apollo Hospital joined the platform",
                "hospital", "SUCCESS", "2 days ago", "Apollo Hospital Dhaka", null, "Dhaka"));
        activities.add(createActivity("ORGANIZATION_VERIFIED", "Organization verified", "Bangladesh Red Crescent verified",
                "verification", "SUCCESS", "3 days ago", "Bangladesh Red Crescent", null, null));
        activities.add(createActivity("CAMPAIGN_COMPLETED", "Campaign completed successfully", "250 units collected from mega camp",
                "campaign", "SUCCESS", "3 days ago", "Sandhani", null, "Dhaka University"));
        activities.add(createActivity("SYSTEM_BACKUP", "Database backup completed", "Automated daily backup successful",
                "system", "SUCCESS", "4 days ago", "System", null, null));
        activities.add(createActivity("USER_DELETED", "User account deleted", "Inactive account removed from system",
                "delete", "SUCCESS", "5 days ago", "Admin", null, null));
        activities.add(createActivity("POST_REPORTED", "Post reported by user", "Inappropriate content flagged for review",
                "report", "PENDING", "5 days ago", "User Report", null, null));
        activities.add(createActivity("BLOOD_REQUEST", "Blood request cancelled", "Patient condition stabilized",
                "blood-request", "CANCELLED", "6 days ago", "Lab Aid Hospital", "O-", "Dhanmondi"));
        activities.add(createActivity("EVENT_CREATED", "Health awareness event created", "Free health checkup camp scheduled",
                "event", "SUCCESS", "6 days ago", "Square Hospital", null, "Panthapath"));

        model.addAttribute("activities", activities);
        model.addAttribute("totalActivities", activities.size());
        model.addAttribute("todayCount", 5);
        model.addAttribute("weekCount", 18);
        model.addAttribute("monthCount", 156);
        model.addAttribute("successCount", 15);
        model.addAttribute("pendingCount", 2);
        model.addAttribute("failedCount", 1);

        System.out.println("📋 Admin Activity Log - Total Activities: " + activities.size());

        return "admin/activity-log";
    }

    private java.util.Map<String, Object> createActivity(String type, String title, String description,
            String category, String status, String time, String user, String bloodGroup, String location) {
        java.util.Map<String, Object> activity = new java.util.HashMap<>();
        activity.put("type", type);
        activity.put("title", title);
        activity.put("description", description);
        activity.put("category", category);
        activity.put("status", status);
        activity.put("time", time);
        activity.put("user", user);
        activity.put("bloodGroup", bloodGroup);
        activity.put("location", location);
        return activity;
    }

    /**
     * Admin Reports Management Page (Super Admin Only) Shows all reported
     * posts, users, and content
     */
    @GetMapping("/reports")
    public String adminReports(HttpSession session, Model model) {
        String accountType = (String) session.getAttribute("accountType");
        Long adminId = (Long) session.getAttribute("adminId");

        if (accountType == null || !"SUPER_ADMIN".equals(accountType)) {
            return "redirect:/login";
        }

        if (adminId != null && adminRepository.findById(adminId).isPresent()) {
            Admin admin = adminRepository.findById(adminId).get();
            if (!admin.getActive()) {
                return "redirect:/login";
            }
            model.addAttribute("adminName", admin.getName());
            model.addAttribute("adminEmail", admin.getEmail());
        } else {
            model.addAttribute("adminName", session.getAttribute("adminName"));
            model.addAttribute("adminEmail", session.getAttribute("adminEmail"));
        }

        // Generate sample reports data (will be replaced with real data from database later)
        java.util.List<java.util.Map<String, Object>> reports = new java.util.ArrayList<>();

        // Pending Reports
        reports.add(createReport(1L, "POST", "Inappropriate Content", "Post contains offensive language and hate speech",
                "John Doe", "Jane Smith", "PENDING", "High", "2 hours ago", "Post ID: 1234"));
        reports.add(createReport(2L, "USER", "Fake Profile", "User is impersonating someone else with fake documents",
                "Sarah Khan", "Ahmed Ali", "PENDING", "Critical", "3 hours ago", "User ID: 567"));
        reports.add(createReport(3L, "POST", "Spam Content", "Repeated spam posts promoting commercial products",
                "Admin Team", "Spammer User", "PENDING", "Medium", "5 hours ago", "Post ID: 2345"));
        reports.add(createReport(4L, "USER", "Harassment", "User is sending threatening messages to other members",
                "Victim User", "Harasser User", "PENDING", "Critical", "6 hours ago", "User ID: 890"));
        reports.add(createReport(5L, "POST", "False Information", "Post spreading misinformation about blood donation",
                "Medical Professional", "Misinformation User", "PENDING", "High", "8 hours ago", "Post ID: 3456"));

        // Under Review Reports
        reports.add(createReport(6L, "POST", "Inappropriate Image", "Post contains disturbing medical images without warning",
                "Concerned User", "Content Creator", "UNDER_REVIEW", "Medium", "yesterday", "Post ID: 4567"));
        reports.add(createReport(7L, "USER", "Scam Activity", "User requesting money in exchange for blood donation",
                "Community Member", "Scammer", "UNDER_REVIEW", "Critical", "yesterday", "User ID: 234"));
        reports.add(createReport(8L, "POST", "Duplicate Content", "Multiple identical posts flooding the feed",
                "Regular User", "Duplicate Poster", "UNDER_REVIEW", "Low", "2 days ago", "Post ID: 5678"));

        // Resolved Reports
        reports.add(createReport(9L, "POST", "Spam", "Commercial advertisement in post",
                "User A", "Advertiser", "RESOLVED", "Medium", "3 days ago", "Post ID: 6789"));
        reports.add(createReport(10L, "USER", "Inappropriate Behavior", "User posting offensive comments",
                "User B", "Offensive User", "RESOLVED", "High", "4 days ago", "User ID: 345"));
        reports.add(createReport(11L, "POST", "Misleading Title", "Post title doesn't match content",
                "User C", "Misleading Poster", "RESOLVED", "Low", "5 days ago", "Post ID: 7890"));

        // Rejected Reports
        reports.add(createReport(12L, "POST", "Not Relevant", "Report was invalid",
                "User D", "Innocent User", "REJECTED", "Low", "6 days ago", "Post ID: 8901"));
        reports.add(createReport(13L, "USER", "False Report", "No evidence of violation found",
                "User E", "Reported User", "REJECTED", "Medium", "1 week ago", "User ID: 456"));

        // Filter reports by status
        java.util.List<java.util.Map<String, Object>> pendingReports = reports.stream()
                .filter(r -> "PENDING".equals(r.get("status")))
                .collect(java.util.stream.Collectors.toList());

        java.util.List<java.util.Map<String, Object>> underReviewReports = reports.stream()
                .filter(r -> "UNDER_REVIEW".equals(r.get("status")))
                .collect(java.util.stream.Collectors.toList());

        java.util.List<java.util.Map<String, Object>> resolvedReports = reports.stream()
                .filter(r -> "RESOLVED".equals(r.get("status")))
                .collect(java.util.stream.Collectors.toList());

        java.util.List<java.util.Map<String, Object>> rejectedReports = reports.stream()
                .filter(r -> "REJECTED".equals(r.get("status")))
                .collect(java.util.stream.Collectors.toList());

        // Filter by type
        long postReports = reports.stream().filter(r -> "POST".equals(r.get("type"))).count();
        long userReports = reports.stream().filter(r -> "USER".equals(r.get("type"))).count();

        // Filter by priority
        long criticalReports = reports.stream().filter(r -> "Critical".equals(r.get("priority"))).count();
        long highReports = reports.stream().filter(r -> "High".equals(r.get("priority"))).count();
        long mediumReports = reports.stream().filter(r -> "Medium".equals(r.get("priority"))).count();

        model.addAttribute("allReports", reports);
        model.addAttribute("pendingReports", pendingReports);
        model.addAttribute("underReviewReports", underReviewReports);
        model.addAttribute("resolvedReports", resolvedReports);
        model.addAttribute("rejectedReports", rejectedReports);

        model.addAttribute("totalReports", reports.size());
        model.addAttribute("pendingCount", pendingReports.size());
        model.addAttribute("underReviewCount", underReviewReports.size());
        model.addAttribute("resolvedCount", resolvedReports.size());
        model.addAttribute("rejectedCount", rejectedReports.size());
        model.addAttribute("postReportsCount", postReports);
        model.addAttribute("userReportsCount", userReports);
        model.addAttribute("criticalCount", criticalReports);
        model.addAttribute("highCount", highReports);
        model.addAttribute("mediumCount", mediumReports);

        System.out.println("🚩 Admin Reports - Total: " + reports.size() + " (Pending: " + pendingReports.size()
                + ", Under Review: " + underReviewReports.size() + ", Resolved: " + resolvedReports.size() + ")");

        return "admin/reports";
    }

    private java.util.Map<String, Object> createReport(Long id, String type, String reason, String description,
            String reportedBy, String reportedUser, String status, String priority, String time, String reference) {
        java.util.Map<String, Object> report = new java.util.HashMap<>();
        report.put("id", id);
        report.put("type", type);
        report.put("reason", reason);
        report.put("description", description);
        report.put("reportedBy", reportedBy);
        report.put("reportedUser", reportedUser);
        report.put("status", status);
        report.put("priority", priority);
        report.put("time", time);
        report.put("reference", reference);
        return report;
    }
}

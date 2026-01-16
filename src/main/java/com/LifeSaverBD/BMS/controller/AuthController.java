package com.LifeSaverBD.BMS.controller;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.LifeSaverBD.BMS.entity.Admin;
import com.LifeSaverBD.BMS.entity.Hospital;
import com.LifeSaverBD.BMS.entity.Organization;
import com.LifeSaverBD.BMS.entity.User;
import com.LifeSaverBD.BMS.repository.AdminRepository;
import com.LifeSaverBD.BMS.repository.HospitalRepository;
import com.LifeSaverBD.BMS.repository.OrganizationRepository;
import com.LifeSaverBD.BMS.service.UserService;

import jakarta.servlet.http.HttpSession;

@Controller
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private HospitalRepository hospitalRepository;

    @Autowired
    private OrganizationRepository organizationRepository;

    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // Show login page
    @GetMapping("/login")
    public String showLoginPage() {
        return "non-user/login";
    }

    // Handle login
    @PostMapping("/login")
    public String handleLogin(
            @RequestParam String email,
            @RequestParam String password,
            @RequestParam(required = false) boolean rememberMe,
            HttpSession session,
            RedirectAttributes redirectAttributes
    ) {
        try {
            System.out.println("=== LOGIN ATTEMPT ===");
            System.out.println("Email: " + email);
            System.out.println("Password length: " + password.length());

            // Temporary hardcoded Super Admin login (for testing)
            if ("superadmin@lifesaverbd.com".equals(email) && "SuperAdmin#2025BD".equals(password)) {
                System.out.println("✅ HARDCODED SUPER ADMIN LOGIN SUCCESS");

                session.setAttribute("accountType", "SUPER_ADMIN");
                session.setAttribute("adminId", 1L);
                session.setAttribute("adminEmail", email);
                session.setAttribute("adminName", "LifeSaverBD");

                if (rememberMe) {
                    session.setMaxInactiveInterval(30 * 24 * 60 * 60); // 30 days
                } else {
                    session.setMaxInactiveInterval(60 * 60); // 1 hour
                }

                return "redirect:/admin/newsfeed";
            }

            // Check for Admin login from database
            Optional<Admin> adminOptional = adminRepository.findByEmailAndActive(email, true);
            if (adminOptional.isPresent()) {
                Admin admin = adminOptional.get();
                System.out.println("Admin found: " + admin.getName());

                if (passwordEncoder.matches(password, admin.getPassword())) {
                    System.out.println("✅ ADMIN LOGIN SUCCESS");

                    // Update last login time
                    admin.setLastLogin(java.time.LocalDateTime.now());
                    adminRepository.save(admin);

                    session.setAttribute("accountType", admin.getAdminType());
                    session.setAttribute("adminId", admin.getId());
                    session.setAttribute("adminEmail", admin.getEmail());
                    session.setAttribute("adminName", admin.getName());

                    if (rememberMe) {
                        session.setMaxInactiveInterval(30 * 24 * 60 * 60); // 30 days
                    } else {
                        session.setMaxInactiveInterval(60 * 60); // 1 hour
                    }

                    // Only Super Admin allowed - redirect to newsfeed
                    return "redirect:/admin/newsfeed";
                } else {
                    System.out.println("❌ ADMIN PASSWORD MISMATCH");
                    redirectAttributes.addFlashAttribute("error", "Invalid email or password");
                    return "redirect:/login?error=true";
                }
            }
            // Try to authenticate as User
            Optional<User> userOptional = userService.findByEmail(email);
            if (userOptional.isPresent()) {
                User user = userOptional.get();
                System.out.println("User found: " + user.getName());
                System.out.println("Stored password starts with: " + user.getPassword().substring(0, Math.min(10, user.getPassword().length())));
                System.out.println("Password match result: " + passwordEncoder.matches(password, user.getPassword()));

                if (passwordEncoder.matches(password, user.getPassword())) {
                    System.out.println("✅ USER LOGIN SUCCESS");
                    session.setAttribute("accountType", "USER");
                    session.setAttribute("userId", user.getId());
                    session.setAttribute("accountId", user.getId()); // unified id for polymorphic access
                    session.setAttribute("userEmail", user.getEmail());
                    session.setAttribute("userName", user.getName());
                    session.setAttribute("userRole", user.getRole().toString());

                    if (rememberMe) {
                        session.setMaxInactiveInterval(30 * 24 * 60 * 60); // 30 days
                    } else {
                        session.setMaxInactiveInterval(60 * 60); // 1 hour
                    }

                    return "redirect:/user/newsfeed";
                } else {
                    System.out.println("❌ USER PASSWORD MISMATCH");
                }
            } else {
                System.out.println("User not found with email: " + email);
            }

            // Try to authenticate as Hospital
            Optional<Hospital> hospitalOptional = hospitalRepository.findByHospitalEmail(email);
            System.out.println("Checking Hospital... Found: " + hospitalOptional.isPresent());
            if (hospitalOptional.isPresent()) {
                Hospital hospital = hospitalOptional.get();
                System.out.println("Hospital found: " + hospital.getHospitalName());
                System.out.println("Password match: " + passwordEncoder.matches(password, hospital.getPassword()));
                if (passwordEncoder.matches(password, hospital.getPassword())) {
                    System.out.println("✅ HOSPITAL LOGIN SUCCESS");
                    session.setAttribute("accountType", "HOSPITAL");
                    session.setAttribute("hospitalId", hospital.getId());
                    session.setAttribute("accountId", hospital.getId());
                    session.setAttribute("userId", hospital.getId()); // Add this for post creation
                    session.setAttribute("hospitalEmail", hospital.getHospitalEmail());
                    session.setAttribute("hospitalName", hospital.getHospitalName());

                    // Create User object for session (for backward compatibility with templates)
                    User hospitalUser = new User();
                    hospitalUser.setId(hospital.getId());
                    hospitalUser.setName(hospital.getHospitalName());
                    hospitalUser.setEmail(hospital.getHospitalEmail());
                    hospitalUser.setRole(User.UserRole.HOSPITAL);
                    session.setAttribute("user", hospitalUser);

                    if (rememberMe) {
                        session.setMaxInactiveInterval(30 * 24 * 60 * 60);
                    } else {
                        session.setMaxInactiveInterval(60 * 60);
                    }

                    return "redirect:/hospital/newsfeed";
                }
            }

            // Try to authenticate as Organization
            Optional<Organization> organizationOptional = organizationRepository.findByOrganizationEmail(email);
            System.out.println("Checking Organization... Found: " + organizationOptional.isPresent());
            if (organizationOptional.isPresent()) {
                Organization organization = organizationOptional.get();
                System.out.println("Organization found: " + organization.getOrganizationName());
                System.out.println("Password match: " + passwordEncoder.matches(password, organization.getPassword()));
                if (passwordEncoder.matches(password, organization.getPassword())) {
                    System.out.println("✅ ORGANIZATION LOGIN SUCCESS");
                    session.setAttribute("accountType", "ORGANIZATION");
                    session.setAttribute("organizationId", organization.getId());
                    session.setAttribute("accountId", organization.getId());
                    session.setAttribute("userId", organization.getId()); // Add this for post creation
                    session.setAttribute("organizationEmail", organization.getOrganizationEmail());
                    session.setAttribute("organizationName", organization.getOrganizationName());

                    if (rememberMe) {
                        session.setMaxInactiveInterval(30 * 24 * 60 * 60);
                    } else {
                        session.setMaxInactiveInterval(60 * 60);
                    }

                    return "redirect:/organization/newsfeed";
                }
            }

            // If no account found or password doesn't match
            redirectAttributes.addFlashAttribute("error", "Invalid email or password");
            return "redirect:/login?error=true";

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Login failed: " + e.getMessage());
            return "redirect:/login?error=true";
        }
    }

    // Show register page
    @GetMapping("/register")
    public String showRegisterPage() {
        return "non-user/register";
    }

    // Handle registration
    @PostMapping("/register")
    public String handleRegister(
            @RequestParam(required = false, defaultValue = "USER") String accountType,
            @RequestParam(required = false) String firstName,
            @RequestParam(required = false) String lastName,
            @RequestParam(required = false) String email,
            @RequestParam String password,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String dateOfBirth,
            @RequestParam(required = false) String gender,
            @RequestParam(required = false) String bloodGroup,
            @RequestParam(required = false) String address,
            // Hospital specific fields
            @RequestParam(required = false) String hospitalName,
            @RequestParam(required = false) String hospitalType,
            @RequestParam(required = false) String licenseNumber,
            @RequestParam(required = false) String hospitalEmail,
            @RequestParam(required = false) String hospitalPhone,
            @RequestParam(required = false) String contactPersonName,
            @RequestParam(required = false) String designation,
            @RequestParam(required = false) String contactPhone,
            @RequestParam(required = false) String contactEmail,
            @RequestParam(required = false) String fullAddress,
            // Organization specific fields
            @RequestParam(required = false) String organizationName,
            @RequestParam(required = false) String organizationType,
            @RequestParam(required = false) String registrationNumber,
            @RequestParam(required = false) String organizationEmail,
            @RequestParam(required = false) String organizationPhone,
            @RequestParam(required = false) String division,
            @RequestParam(required = false) String district,
            @RequestParam(required = false) String upazila,
            RedirectAttributes redirectAttributes
    ) {
        try {
            System.out.println("=== REGISTRATION ATTEMPT ===");
            System.out.println("Account Type: " + accountType);
            System.out.println("Email: " + email);
            System.out.println("Password received: " + (password != null ? "Yes" : "No"));

            // Handle based on account type
            if ("USER".equals(accountType)) {
                // Check if email already exists
                if (userService.emailExists(email)) {
                    redirectAttributes.addFlashAttribute("error", "Email already exists");
                    return "redirect:/register";
                }

                System.out.println("Creating USER account...");

                // Create new user
                User user = new User();

                // Set name (combine firstName and lastName)
                if (firstName != null && lastName != null) {
                    user.setName(firstName + " " + lastName);
                    user.setFirstName(firstName);
                    user.setLastName(lastName);
                } else if (firstName != null) {
                    user.setName(firstName);
                    user.setFirstName(firstName);
                }

                user.setEmail(email);
                user.setPassword(password);
                user.setPhone(phone);
                user.setDateOfBirth(dateOfBirth);
                user.setGender(gender);
                user.setBloodGroup(bloodGroup);
                user.setAddress(address != null ? address : fullAddress);
                user.setRole(User.UserRole.USER);

                // Save user to database
                userService.registerUser(user);

            } else if ("HOSPITAL".equals(accountType)) {
                System.out.println("Creating HOSPITAL account...");
                System.out.println("Hospital Name: " + hospitalName);
                System.out.println("Hospital Email: " + hospitalEmail);

                // Check if email already exists
                if (hospitalRepository.existsByHospitalEmail(hospitalEmail)) {
                    redirectAttributes.addFlashAttribute("error", "Hospital email already exists");
                    return "redirect:/register";
                }

                // Create new hospital
                Hospital hospital = new Hospital();
                hospital.setHospitalName(hospitalName);
                hospital.setHospitalType(hospitalType);
                hospital.setLicenseNumber(licenseNumber);
                hospital.setHospitalEmail(hospitalEmail);
                hospital.setHospitalPhone(hospitalPhone);
                hospital.setContactPersonName(contactPersonName);
                hospital.setDesignation(designation);
                hospital.setContactPhone(contactPhone);
                hospital.setContactEmail(contactEmail);
                hospital.setFullAddress(fullAddress);
                hospital.setPassword(passwordEncoder.encode(password));

                // Save hospital to database
                hospitalRepository.save(hospital);

                System.out.println("✅ HOSPITAL REGISTERED SUCCESSFULLY");
                System.out.println("Hospital ID: " + hospital.getId());

            } else if ("ORGANIZATION".equals(accountType)) {
                System.out.println("Creating ORGANIZATION account...");
                System.out.println("Organization Name: " + organizationName);
                System.out.println("Organization Email: " + organizationEmail);

                // Check if email already exists
                if (organizationRepository.existsByOrganizationEmail(organizationEmail)) {
                    redirectAttributes.addFlashAttribute("error", "Organization email already exists");
                    return "redirect:/register";
                }

                // Create new organization
                Organization organization = new Organization();
                organization.setOrganizationName(organizationName);
                organization.setOrganizationType(organizationType);
                organization.setRegistrationNumber(registrationNumber);
                organization.setOrganizationEmail(organizationEmail);
                organization.setOrganizationPhone(organizationPhone);
                organization.setContactPersonName(contactPersonName);
                organization.setDesignation(designation);
                organization.setContactPhone(contactPhone);
                organization.setContactEmail(contactEmail);
                organization.setDivision(division);
                organization.setDistrict(district);
                organization.setUpazila(upazila);
                organization.setFullAddress(fullAddress);
                organization.setPassword(passwordEncoder.encode(password));

                // Save organization to database
                organizationRepository.save(organization);

                System.out.println("✅ ORGANIZATION REGISTERED SUCCESSFULLY");
                System.out.println("Organization ID: " + organization.getId());
            }

            // Redirect to login with success message
            redirectAttributes.addFlashAttribute("success", "Registration successful! Please login.");
            return "redirect:/login?success=true";

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Registration failed: " + e.getMessage());
            return "redirect:/register";
        }
    }

    // Show forgot password page
    @GetMapping("/forgot-password")
    public String showForgotPasswordPage() {
        return "non-user/forgot-password";
    }

    // Handle forgot password
    @PostMapping("/forgot-password")
    public String handleForgotPassword(
            @RequestParam String email,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        String token = userService.generatePasswordResetToken(email);

        if (token != null) {
            // In production, send email with reset link
            String resetLink = "http://localhost:8080/reset-password?token=" + token;

            // For now, just show success message
            // TODO: Implement email service to send reset link
            redirectAttributes.addFlashAttribute("success",
                    "Password reset link has been sent to your email. Please check your inbox.");
            redirectAttributes.addFlashAttribute("resetLink", resetLink); // For testing only
            return "redirect:/forgot-password";
        }

        redirectAttributes.addFlashAttribute("error", "No account found with this email address.");
        return "redirect:/forgot-password";
    }

    // Show reset password page
    @GetMapping("/reset-password")
    public String showResetPasswordPage(@RequestParam String token, Model model) {
        if (userService.validateResetToken(token)) {
            model.addAttribute("token", token);
            return "non-user/reset-password";
        }

        model.addAttribute("error", "Invalid or expired reset link");
        return "non-user/reset-password";
    }

    // Handle reset password
    @PostMapping("/reset-password")
    public String handleResetPassword(
            @RequestParam String token,
            @RequestParam String newPassword,
            @RequestParam String confirmPassword,
            RedirectAttributes redirectAttributes
    ) {
        if (!newPassword.equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute("error", "Passwords do not match");
            return "redirect:/reset-password?token=" + token;
        }

        if (userService.resetPassword(token, newPassword)) {
            redirectAttributes.addFlashAttribute("success",
                    "Your password has been successfully reset. You can now log in with your new password.");
            return "redirect:/login";
        }

        redirectAttributes.addFlashAttribute("error", "Invalid or expired reset link");
        return "redirect:/reset-password?token=" + token;
    }

    // Logout
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

    // Privacy Policy Page
    @GetMapping("/privacy-policy")
    public String showPrivacyPolicy() {
        return "non-user/privacy-policy";
    }
}

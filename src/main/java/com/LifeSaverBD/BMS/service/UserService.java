package com.LifeSaverBD.BMS.service;

import com.LifeSaverBD.BMS.entity.User;
import com.LifeSaverBD.BMS.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
public class UserService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    // Register new user
    public User registerUser(User user) {
        System.out.println("=== UserService.registerUser ===");
        System.out.println("Email: " + user.getEmail());
        System.out.println("Password before encoding: " + user.getPassword().substring(0, Math.min(10, user.getPassword().length())));
        
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        
        System.out.println("Password after encoding: " + user.getPassword().substring(0, Math.min(10, user.getPassword().length())));
        
        User savedUser = userRepository.save(user);
        System.out.println("✅ User saved with ID: " + savedUser.getId());
        
        return savedUser;
    }
    
    // Find user by email
    public Optional<User> findByEmail(String email) {
        return userRepository.findByEmail(email);
    }
    
    // Check if email exists
    public boolean emailExists(String email) {
        return userRepository.existsByEmail(email);
    }
    
    // Generate password reset token
    public String generatePasswordResetToken(String email) {
        Optional<User> userOptional = userRepository.findByEmail(email);
        
        if (userOptional.isPresent()) {
            User user = userOptional.get();
            String token = UUID.randomUUID().toString();
            user.setResetToken(token);
            user.setResetTokenExpiry(LocalDateTime.now().plusMinutes(30)); // 30 minutes validity
            userRepository.save(user);
            return token;
        }
        
        return null;
    }
    
    // Validate reset token
    public boolean validateResetToken(String token) {
        Optional<User> userOptional = userRepository.findByResetTokenAndResetTokenExpiryAfter(
            token, 
            LocalDateTime.now()
        );
        return userOptional.isPresent();
    }
    
    // Reset password
    public boolean resetPassword(String token, String newPassword) {
        Optional<User> userOptional = userRepository.findByResetTokenAndResetTokenExpiryAfter(
            token, 
            LocalDateTime.now()
        );
        
        if (userOptional.isPresent()) {
            User user = userOptional.get();
            user.setPassword(passwordEncoder.encode(newPassword));
            user.setResetToken(null);
            user.setResetTokenExpiry(null);
            userRepository.save(user);
            return true;
        }
        
        return false;
    }
    
    // Authenticate user
    public boolean authenticate(String email, String password) {
        Optional<User> userOptional = userRepository.findByEmail(email);
        
        if (userOptional.isPresent()) {
            User user = userOptional.get();
            return passwordEncoder.matches(password, user.getPassword());
        }
        
        return false;
    }
}

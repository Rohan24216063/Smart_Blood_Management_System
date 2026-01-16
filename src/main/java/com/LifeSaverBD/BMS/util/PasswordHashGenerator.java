package com.LifeSaverBD.BMS.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * Utility class to generate BCrypt password hashes Run this class to generate
 * password hashes for admin accounts
 */
public class PasswordHashGenerator {

    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        // Generate password hash for Super Admin only
        String password = "SuperAdmin#2025BD";
        String hash = encoder.encode(password);

        System.out.println("=== PASSWORD HASH GENERATOR ===");
        System.out.println();
        System.out.println("Super Admin Credentials:");
        System.out.println("Email: superadmin@lifesaverbd.com");
        System.out.println("Password: " + password);
        System.out.println("Hash: " + hash);
        System.out.println();
        System.out.println("=== SQL INSERT STATEMENT ===");
        System.out.println();
        System.out.println("INSERT INTO admins (email, password, name, admin_type, phone_number, active) VALUES");
        System.out.println("('superadmin@lifesaverbd.com', '" + hash + "', 'Super Administrator', 'SUPER_ADMIN', '01700000002', TRUE);");
    }
}

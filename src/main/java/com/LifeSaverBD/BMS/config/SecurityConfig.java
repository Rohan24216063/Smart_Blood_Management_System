package com.LifeSaverBD.BMS.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/home", "/login", "/register", "/about", "/contact",
                        "/forgot-password", "/reset-password", "/privacy-policy",
                        "/css/**", "/js/**", "/images/**", "/static/**", "/uploads/**",
                        "/hospital/**", "/api/**", "/user/**", "/organization/**").permitAll() // Allow all hospital, API, user and organization routes
                .anyRequest().permitAll() // Allow all for now
                )
                .formLogin(form -> form.disable()) // Disable Spring Security's default form login
                .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .permitAll()
                )
                .csrf(csrf -> csrf.disable()); // Disable CSRF for development

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}

package com.example.loginbackend.service;

import com.example.loginbackend.dto.AuthResponse;
import com.example.loginbackend.dto.LoginRequest;
import com.example.loginbackend.dto.RegisterRequest;
import com.example.loginbackend.entity.User;
import com.example.loginbackend.repository.UserRepository;
import com.example.loginbackend.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.Optional;

@Service
public class UserService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    public AuthResponse register(RegisterRequest request) {
        // Check if passwords match
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            return new AuthResponse(null, "Passwords do not match", false);
        }
        
        // Check if user already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            return new AuthResponse(null, "User with this email already exists", false);
        }
        
        // Create new user
        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        
        userRepository.save(user);
        
        // Generate JWT token
        String token = jwtUtil.generateToken(user.getEmail());
        
        return new AuthResponse(token, "Registration successful", true, user.getName(), user.getEmail());
    }
    
    public AuthResponse login(LoginRequest request) {
        Optional<User> userOptional = userRepository.findByEmail(request.getEmail());
        
        if (userOptional.isEmpty()) {
            return new AuthResponse(null, "Invalid email or password", false);
        }
        
        User user = userOptional.get();
        
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            return new AuthResponse(null, "Invalid email or password", false);
        }
        
        // Generate JWT token
        String token = jwtUtil.generateToken(user.getEmail());
        
        return new AuthResponse(token, "Login successful", true, user.getName(), user.getEmail());
    }
    
    public AuthResponse forgotPassword(String email) {
        Optional<User> userOptional = userRepository.findByEmail(email);
        
        if (userOptional.isEmpty()) {
            return new AuthResponse(null, "If a user with this email exists, a reset link will be sent", true);
        }
        
        User user = userOptional.get();
        
        // Generate reset token
        String resetToken = generateResetToken();
        user.setResetToken(resetToken);
        user.setResetTokenExpiry(System.currentTimeMillis() + (15 * 60 * 1000)); // 15 minutes
        
        userRepository.save(user);
        
        // In a real application, you would send an email here
        System.out.println("Reset token for " + email + ": " + resetToken);
        
        return new AuthResponse(null, "If a user with this email exists, a reset link will be sent", true);
    }
    
    public AuthResponse resetPassword(String token, String newPassword) {
        Optional<User> userOptional = userRepository.findByResetToken(token);
        
        if (userOptional.isEmpty()) {
            return new AuthResponse(null, "Invalid or expired reset token", false);
        }
        
        User user = userOptional.get();
        
        // Check if token is expired
        if (user.getResetTokenExpiry() < System.currentTimeMillis()) {
            return new AuthResponse(null, "Reset token has expired", false);
        }
        
        // Update password and clear reset token
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setResetToken(null);
        user.setResetTokenExpiry(null);
        
        userRepository.save(user);
        
        return new AuthResponse(null, "Password reset successful", true);
    }
    
    private String generateResetToken() {
        SecureRandom random = new SecureRandom();
        StringBuilder token = new StringBuilder();
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        
        for (int i = 0; i < 32; i++) {
            token.append(chars.charAt(random.nextInt(chars.length())));
        }
        
        return token.toString();
    }
} 
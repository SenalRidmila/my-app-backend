package com.example.loginbackend.dto;

public class AuthResponse {
    
    private String token;
    private String message;
    private boolean success;
    private String name;
    private String email;
    
    // Constructors
    public AuthResponse() {}
    
    public AuthResponse(String token, String message, boolean success) {
        this.token = token;
        this.message = message;
        this.success = success;
    }
    
    public AuthResponse(String token, String message, boolean success, String name, String email) {
        this.token = token;
        this.message = message;
        this.success = success;
        this.name = name;
        this.email = email;
    }
    
    // Getters and Setters
    public String getToken() {
        return token;
    }
    
    public void setToken(String token) {
        this.token = token;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public boolean isSuccess() {
        return success;
    }
    
    public void setSuccess(boolean success) {
        this.success = success;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
} 
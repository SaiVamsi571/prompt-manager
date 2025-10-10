package org.auth.service.dto;

public class AuthResponse {
    private String token;
    private String message;

    // Constructor with arguments
    public AuthResponse(String token, String message) {
        this.token = token;
        this.message = message;
    }

    // Optional: default no-arg constructor
    public AuthResponse() {}

    // Getters and Setters
    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}

// AuthResponse.java
package com.example.taskflow.dto;

public record AuthResponse(String token, String tokenType, long expiresInMinutes) {}
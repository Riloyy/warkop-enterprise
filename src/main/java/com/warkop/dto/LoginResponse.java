package com.warkop.dto;

public record LoginResponse(
        String accessToken,
        String tokenType,
        long expiresIn,
        String username,
        String fullName,
        String role
) {
}

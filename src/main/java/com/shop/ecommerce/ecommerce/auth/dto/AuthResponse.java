package com.shop.ecommerce.ecommerce.auth.dto;

public record AuthResponse(String accessToken, String refreshToken,
                           String tokenType, long expiresInSeconds) {
}
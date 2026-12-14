package com.shop.ecommerce.ecommerce.auth.dto;

import jakarta.validation.constraints.*;

public record RegisterRequest(
        @NotBlank @Email @Size(max = 255) String email,
        @NotBlank @Size(min = 8, max = 72) String password,   // BCrypt reads max 72 bytes
        @NotBlank @Size(max = 150) String fullName) {
}
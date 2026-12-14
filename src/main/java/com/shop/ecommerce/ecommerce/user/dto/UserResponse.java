package com.shop.ecommerce.ecommerce.user.dto;

import com.shop.ecommerce.ecommerce.user.Role;
import com.shop.ecommerce.ecommerce.user.User;

import java.time.Instant;

public record UserResponse(
        Long id,
        String email,
        String fullName,
        Role role,
        Instant createdAt
) {
    public static UserResponse from(User u) {
        return new UserResponse(
                u.getId(),
                u.getEmail(),
                u.getFullName(),
                u.getRole(),
                u.getCreatedAt()
        );
    }
}
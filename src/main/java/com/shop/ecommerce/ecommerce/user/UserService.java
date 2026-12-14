package com.shop.ecommerce.ecommerce.user;

import com.shop.ecommerce.ecommerce.auth.AuthService;
import com.shop.ecommerce.ecommerce.common.exception.ResourceNotFoundException;
import com.shop.ecommerce.ecommerce.user.dto.ChangePasswordRequest;
import com.shop.ecommerce.ecommerce.user.dto.UpdateProfileRequest;
import com.shop.ecommerce.ecommerce.user.dto.UserResponse;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final AuthService authService;

    public UserService(UserRepository users, PasswordEncoder encoder, AuthService authService) {
        this.users = users;
        this.encoder = encoder;
        this.authService = authService;
    }

    @Transactional(readOnly = true)
    public UserResponse getProfile(Long userId) {
        return UserResponse.from(find(userId));
    }

    @Transactional
    public UserResponse updateProfile(Long userId, UpdateProfileRequest req) {
        User user = find(userId);
        user.setFullName(req.fullName().trim());
        return UserResponse.from(user);
    }

    @Transactional
    public void changePassword(Long userId, ChangePasswordRequest req) {
        User user = find(userId);
        if (!encoder.matches(req.currentPassword(), user.getPasswordHash())) {
            throw new BadCredentialsException("Current password is incorrect");
        }
        user.setPasswordHash(encoder.encode(req.newPassword()));
        authService.revokeAllTokens(userId);   // force login again on other devices
    }

    private User find(Long id) {
        return users.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
}
package com.shop.ecommerce.ecommerce.auth;

import com.shop.ecommerce.ecommerce.auth.dto.*;
import com.shop.ecommerce.ecommerce.common.exception.ConflictException;
import com.shop.ecommerce.ecommerce.common.util.TokenHasher;
import com.shop.ecommerce.ecommerce.user.Role;
import com.shop.ecommerce.ecommerce.user.User;
import com.shop.ecommerce.ecommerce.user.UserRepository;
import com.shop.ecommerce.ecommerce.user.dto.UserResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;

@Service
public class AuthService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final UserRepository users;
    private final RefreshTokenRepository refreshTokens;
    private final PasswordEncoder encoder;
    private final JwtService jwtService;
    private final long refreshDays;

    public AuthService(UserRepository users, RefreshTokenRepository refreshTokens,
                       PasswordEncoder encoder, JwtService jwtService,
                       @Value("${app.jwt.refresh-token-days}") long refreshDays) {
        this.users = users;
        this.refreshTokens = refreshTokens;
        this.encoder = encoder;
        this.jwtService = jwtService;
        this.refreshDays = refreshDays;
    }

    @Transactional
    public UserResponse register(RegisterRequest req) {
        String email = req.email().trim().toLowerCase();
        if (users.existsByEmail(email)) {
            throw new ConflictException("Email already registered");
        }
        User user = new User();
        user.setEmail(email);
        user.setPasswordHash(encoder.encode(req.password()));
        user.setFullName(req.fullName().trim());
        user.setRole(Role.CUSTOMER);
        return UserResponse.from(users.save(user));
    }

    @Transactional
    public AuthResponse login(LoginRequest req) {
        User user = users.findByEmail(req.email().trim().toLowerCase())
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));
        if (!user.isEnabled() || !encoder.matches(req.password(), user.getPasswordHash())) {
            throw new BadCredentialsException("Invalid email or password");
        }
        return issueTokens(user);
    }

    @Transactional
    public AuthResponse refresh(String rawToken) {
        RefreshToken stored = refreshTokens.findByTokenHash(TokenHasher.sha256(rawToken))
                .orElseThrow(() -> new BadCredentialsException("Invalid refresh token"));
        if (stored.isRevoked() || stored.getExpiresAt().isBefore(Instant.now())) {
            throw new BadCredentialsException("Refresh token expired or revoked");
        }
        User user = stored.getUser();
        if (!user.isEnabled()) {
            throw new BadCredentialsException("Account disabled");
        }
        stored.setRevoked(true);          // rotation: each refresh token works once
        return issueTokens(user);
    }

    @Transactional
    public void logout(Long userId, String rawToken) {
        refreshTokens.findByTokenHash(TokenHasher.sha256(rawToken))
                .filter(t -> t.getUser().getId().equals(userId))
                .ifPresent(t -> t.setRevoked(true));
    }

    @Transactional
    public void revokeAllTokens(Long userId) {
        refreshTokens.revokeAllByUserId(userId);
    }

    private AuthResponse issueTokens(User user) {
        String raw = newRawToken();
        RefreshToken rt = new RefreshToken();
        rt.setUser(user);
        rt.setTokenHash(TokenHasher.sha256(raw));
        rt.setExpiresAt(Instant.now().plus(refreshDays, ChronoUnit.DAYS));
        refreshTokens.save(rt);

        return new AuthResponse(jwtService.generateAccessToken(user), raw,
                "Bearer", jwtService.getAccessTokenSeconds());
    }

    private static String newRawToken() {
        byte[] bytes = new byte[48];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
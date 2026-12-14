package com.shop.ecommerce.ecommerce.user;

import com.shop.ecommerce.ecommerce.user.dto.ChangePasswordRequest;
import com.shop.ecommerce.ecommerce.user.dto.UpdateProfileRequest;
import com.shop.ecommerce.ecommerce.user.dto.UserResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users/me")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public UserResponse me(@AuthenticationPrincipal Long userId) {
        return userService.getProfile(userId);
    }

    @PutMapping
    public UserResponse update(@AuthenticationPrincipal Long userId,
                               @Valid @RequestBody UpdateProfileRequest req) {
        return userService.updateProfile(userId, req);
    }

    @PostMapping("/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changePassword(@AuthenticationPrincipal Long userId,
                               @Valid @RequestBody ChangePasswordRequest req) {
        userService.changePassword(userId, req);
    }
}
package com.anil.ecommerce.authenticationservice.controller;

import com.anil.ecommerce.authenticationservice.dto.AuthResponse;
import com.anil.ecommerce.authenticationservice.dto.RegisterRequest;
import com.anil.ecommerce.authenticationservice.entity.AppUser;
import com.anil.ecommerce.authenticationservice.service.UserService;
import com.anil.ecommerce.authenticationservice.dto.LoginRequest;
import com.anil.ecommerce.authenticationservice.dto.UserProfileResponse;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import com.anil.ecommerce.authenticationservice.dto.RefreshTokenRequest;
import java.util.Map;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(
            @Valid @RequestBody RegisterRequest request) {

        AppUser user = userService.registerUser(request);

        AuthResponse response = new AuthResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole().name(),
                null,
                null,
                null
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request) {

        AuthResponse response = userService.login(request);

        return ResponseEntity.ok(response);
    }


    @GetMapping("/me")
    public ResponseEntity<UserProfileResponse> getCurrentUser(
            @AuthenticationPrincipal UserDetails userDetails) {

        UserProfileResponse response =
                userService.getUserProfile(userDetails.getUsername());

        return ResponseEntity.ok(response);
    }


    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refreshAccessToken(
            @Valid @RequestBody RefreshTokenRequest request) {

        AuthResponse response =
                userService.refreshAccessToken(request.refreshToken());

        return ResponseEntity.ok(response);
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout(
            @Valid @RequestBody RefreshTokenRequest request) {

        userService.logout(request.refreshToken());

        return ResponseEntity.ok(
                Map.of("message", "Logged out successfully")
        );
    }


}
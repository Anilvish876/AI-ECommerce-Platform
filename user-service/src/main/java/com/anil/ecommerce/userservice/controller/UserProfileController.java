package com.anil.ecommerce.userservice.controller;

import com.anil.ecommerce.userservice.dto.UserProfileRequest;
import com.anil.ecommerce.userservice.dto.UserProfileResponse;
import com.anil.ecommerce.userservice.service.UserProfileService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
public class UserProfileController {

    private final UserProfileService userProfileService;

    public UserProfileController(
            UserProfileService userProfileService) {
        this.userProfileService = userProfileService;
    }

    @PostMapping("/me/profile")
    public ResponseEntity<UserProfileResponse> createProfile(
            Authentication authentication,
            @Valid @RequestBody UserProfileRequest request) {

        UUID userId = (UUID) authentication.getPrincipal();

        UserProfileResponse response =
                userProfileService.createProfile(userId, request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/me/profile")
    public ResponseEntity<UserProfileResponse> getProfile(
            Authentication authentication) {

        UUID userId = (UUID) authentication.getPrincipal();

        UserProfileResponse response =
                userProfileService.getProfile(userId);

        return ResponseEntity.ok(response);
    }

    @PutMapping("/me/profile")
    public ResponseEntity<UserProfileResponse> updateProfile(
            Authentication authentication,
            @Valid @RequestBody UserProfileRequest request) {

        UUID userId = (UUID) authentication.getPrincipal();

        UserProfileResponse response =
                userProfileService.updateProfile(userId, request);

        return ResponseEntity.ok(response);
    }
}
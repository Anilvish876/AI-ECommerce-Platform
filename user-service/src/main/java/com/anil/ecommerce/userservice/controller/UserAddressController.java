package com.anil.ecommerce.userservice.controller;

import com.anil.ecommerce.userservice.dto.UserAddressRequest;
import com.anil.ecommerce.userservice.dto.UserAddressResponse;
import com.anil.ecommerce.userservice.service.UserAddressService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users/me/addresses")
public class UserAddressController {

    private final UserAddressService userAddressService;

    public UserAddressController(
            UserAddressService userAddressService) {
        this.userAddressService = userAddressService;
    }

    // Create a new address
    @PostMapping
    public ResponseEntity<UserAddressResponse> createAddress(
            Authentication authentication,
            @Valid @RequestBody UserAddressRequest request) {

        UUID userId = (UUID) authentication.getPrincipal();

        UserAddressResponse response =
                userAddressService.createAddress(userId, request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // Retrieve all addresses of authenticated user
    @GetMapping
    public ResponseEntity<Page<UserAddressResponse>> getAllAddresses(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir) {

        UUID userId = (UUID) authentication.getPrincipal();

        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException("Invalid pagination parameters");
        }

        Page<UserAddressResponse> response =
                userAddressService.getAllAddresses(
                        userId, page, size, sortBy, sortDir
                );

        return ResponseEntity.ok(response);
    }
    // Update an existing address
    @PutMapping("/{addressId}")
    public ResponseEntity<UserAddressResponse> updateAddress(
            Authentication authentication,
            @PathVariable UUID addressId,
            @Valid @RequestBody UserAddressRequest request) {

        UUID userId = (UUID) authentication.getPrincipal();

        UserAddressResponse response =
                userAddressService.updateAddress(
                        userId,
                        addressId,
                        request
                );

        return ResponseEntity.ok(response);
    }

    // Delete an existing address
    @DeleteMapping("/{addressId}")
    public ResponseEntity<Void> deleteAddress(
            Authentication authentication,
            @PathVariable UUID addressId) {

        UUID userId = (UUID) authentication.getPrincipal();

        userAddressService.deleteAddress(userId, addressId);

        return ResponseEntity.noContent().build();
    }

    // Set an address as default
    @PatchMapping("/{addressId}/default")
    public ResponseEntity<UserAddressResponse> setDefaultAddress(
            Authentication authentication,
            @PathVariable UUID addressId) {

        UUID userId = (UUID) authentication.getPrincipal();

        UserAddressResponse response =
                userAddressService.setDefaultAddress(userId, addressId);

        return ResponseEntity.ok(response);
    }
}
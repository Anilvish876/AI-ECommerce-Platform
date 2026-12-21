package com.anil.ecommerce.userservice.dto;

import java.time.Instant;
import java.util.UUID;

public record UserProfileResponse(

        UUID id,

        UUID userId,

        String phoneNumber,

        String profileImageUrl,

        String bio,

        Instant createdAt,

        Instant updatedAt
) {}
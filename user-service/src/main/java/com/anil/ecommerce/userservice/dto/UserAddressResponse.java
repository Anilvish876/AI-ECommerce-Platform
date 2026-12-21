package com.anil.ecommerce.userservice.dto;

import java.time.Instant;
import java.util.UUID;

public record UserAddressResponse(

        UUID id,
        UUID userId,
        String fullName,
        String phoneNumber,
        String addressLine1,
        String addressLine2,
        String city,
        String state,
        String postalCode,
        String country,
        String addressType,
        boolean defaultAddress,
        Instant createdAt,
        Instant updatedAt

) {}

package com.anil.ecommerce.authenticationservice.dto;

import java.util.UUID;

public record UserProfileResponse(
        UUID userId,
        String name,
        String email,
        String role
) {
}

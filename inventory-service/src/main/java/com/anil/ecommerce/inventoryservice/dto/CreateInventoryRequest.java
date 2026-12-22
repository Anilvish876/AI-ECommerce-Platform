
package com.anil.ecommerce.inventoryservice.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.util.UUID;

public record CreateInventoryRequest(

        @NotNull(message = "Product ID is required")
        UUID productId,

        @NotNull(message = "Initial quantity is required")
        @PositiveOrZero(message = "Initial quantity cannot be negative")
        Integer totalQuantity

) {
}

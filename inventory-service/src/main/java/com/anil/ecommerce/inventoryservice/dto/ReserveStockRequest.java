
package com.anil.ecommerce.inventoryservice.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.UUID;

public record ReserveStockRequest(

        @NotNull(message = "Order ID is required")
        UUID orderId,

        @NotNull(message = "Quantity is required")
        @Positive(message = "Reservation quantity must be greater than zero")
        Integer quantity

) {
}

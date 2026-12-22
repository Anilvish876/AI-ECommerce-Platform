
package com.anil.ecommerce.inventoryservice.dto;

import com.anil.ecommerce.inventoryservice.entity.ReservationStatus;

import java.time.Instant;
import java.util.UUID;

public record StockReservationResponse(
        UUID id,
        UUID orderId,
        UUID productId,
        Integer quantity,
        ReservationStatus status,
        Instant createdAt,
        Instant updatedAt
) {}

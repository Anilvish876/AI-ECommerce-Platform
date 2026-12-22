package com.anil.ecommerce.orderservice.dto;

import java.time.Instant;
import java.util.UUID;

public record StockReservationResponse(
        UUID id,
        UUID orderId,
        UUID productId,
        Integer quantity,
        String status,
        Instant createdAt,
        Instant updatedAt
) {}
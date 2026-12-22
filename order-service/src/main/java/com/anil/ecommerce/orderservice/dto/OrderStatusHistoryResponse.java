
package com.anil.ecommerce.orderservice.dto;

import com.anil.ecommerce.orderservice.enums.OrderStatus;

import java.time.Instant;
import java.util.UUID;

public record OrderStatusHistoryResponse(
        UUID id,
        UUID orderId,
        OrderStatus previousStatus,
        OrderStatus newStatus,
        UUID changedBy,
        Instant changedAt
) {
}

package com.anil.ecommerce.orderservice.dto;

import com.anil.ecommerce.orderservice.enums.OrderStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record OrderResponse(

        UUID id,

        UUID userId,

        OrderStatus status,

        BigDecimal totalAmount,

        List<OrderItemResponse> items,

        Instant createdAt,

        Instant updatedAt

) {
}
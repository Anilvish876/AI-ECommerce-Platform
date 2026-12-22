package com.anil.ecommerce.orderservice.dto;

import java.util.UUID;

public record ReserveStockRequest(
        UUID orderId,
        Integer quantity
) {}
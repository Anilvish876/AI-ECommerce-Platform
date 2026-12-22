package com.anil.ecommerce.orderservice.dto;

import com.anil.ecommerce.orderservice.enums.OrderStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateOrderStatusRequest(

        @NotNull(message = "Order status is required")
        OrderStatus status

) {}
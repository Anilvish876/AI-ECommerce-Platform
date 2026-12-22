package com.anil.ecommerce.orderservice.exception;

import com.anil.ecommerce.orderservice.enums.OrderStatus;

import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class InvalidOrderStatusTransitionException extends RuntimeException {

    public InvalidOrderStatusTransitionException(
            UUID orderId,
            OrderStatus currentStatus,
            OrderStatus requestedStatus
    ) {
        super(
                "Cannot change order status from "
                        + currentStatus
                        + " to "
                        + requestedStatus
                        + ". Order ID: "
                        + orderId
        );
    }
}
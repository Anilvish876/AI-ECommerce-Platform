package com.anil.ecommerce.orderservice.exception;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class OrderCancellationNotAllowedException extends RuntimeException {

    public OrderCancellationNotAllowedException(UUID orderId) {
        super("Order cannot be cancelled because its current status does not allow cancellation. Order ID: " + orderId);
    }
}

package com.anil.ecommerce.orderservice.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.UUID;

@ResponseStatus(HttpStatus.CONFLICT)
public class ConcurrentOrderModificationException extends RuntimeException {

    public ConcurrentOrderModificationException(UUID orderId) {
        super("Order was modified by another request. Please retry. Order ID: " + orderId);
    }
}

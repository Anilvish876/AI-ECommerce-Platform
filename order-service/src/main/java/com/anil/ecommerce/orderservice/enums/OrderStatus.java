package com.anil.ecommerce.orderservice.enums;

public enum OrderStatus {

    PENDING,
    CONFIRMED,
    PROCESSING,
    SHIPPED,
    DELIVERED,
    CANCELLED;

    public boolean canTransitionTo(OrderStatus newStatus) {

        return switch (this) {

            case PENDING ->
                    newStatus == CONFIRMED ||
                            newStatus == CANCELLED;

            case CONFIRMED ->
                    newStatus == PROCESSING;

            case PROCESSING ->
                    newStatus == SHIPPED;

            case SHIPPED ->
                    newStatus == DELIVERED;

            case DELIVERED, CANCELLED -> false;
        };
    }
}
package com.anil.ecommerce.orderservice.mapper;

import com.anil.ecommerce.orderservice.dto.OrderItemResponse;
import com.anil.ecommerce.orderservice.dto.OrderResponse;
import com.anil.ecommerce.orderservice.dto.OrderStatusHistoryResponse;
import com.anil.ecommerce.orderservice.entity.Order;
import com.anil.ecommerce.orderservice.entity.OrderItem;
import com.anil.ecommerce.orderservice.entity.OrderStatusHistory;

import java.util.List;

public class OrderMapper {

    private OrderMapper() {
        // Prevent object creation
    }

    public static OrderResponse toOrderResponse(Order order) {

        List<OrderItemResponse> itemResponses = order.getItems()
                .stream()
                .map(OrderMapper::toOrderItemResponse)
                .toList();

        return new OrderResponse(
                order.getId(),
                order.getUserId(),
                order.getStatus(),
                order.getTotalAmount(),
                itemResponses,
                order.getCreatedAt(),
                order.getUpdatedAt()
        );
    }

    private static OrderItemResponse toOrderItemResponse(OrderItem item) {

        return new OrderItemResponse(
                item.getId(),
                item.getProductId(),
                item.getProductName(),
                item.getQuantity(),
                item.getUnitPrice(),
                item.getSubtotal()
        );
    }

    public static OrderStatusHistoryResponse toHistoryResponse(
            OrderStatusHistory history
    ) {
        return new OrderStatusHistoryResponse(
                history.getId(),
                history.getOrderId(),
                history.getPreviousStatus(),
                history.getNewStatus(),
                history.getChangedBy(),
                history.getChangedAt()
        );
    }
}
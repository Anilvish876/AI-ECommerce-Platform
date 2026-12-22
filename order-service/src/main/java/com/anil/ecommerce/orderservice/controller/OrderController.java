package com.anil.ecommerce.orderservice.controller;

import com.anil.ecommerce.orderservice.dto.CreateOrderRequest;
import com.anil.ecommerce.orderservice.dto.OrderResponse;
import com.anil.ecommerce.orderservice.dto.OrderStatusHistoryResponse;
import com.anil.ecommerce.orderservice.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import com.anil.ecommerce.orderservice.enums.OrderStatus;
import com.anil.ecommerce.orderservice.dto.UpdateOrderStatusRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse createOrder(
            @AuthenticationPrincipal UUID userId,
            @Valid @RequestBody CreateOrderRequest request
    ) {
        return orderService.createOrder(userId, request);
    }

    @GetMapping("/{orderId}")
    public OrderResponse getOrderById(
            @PathVariable UUID orderId,
            @AuthenticationPrincipal UUID userId
    ) {
        return orderService.getOrderById(orderId, userId);
    }

    @GetMapping
    public Page<OrderResponse> getOrdersByUserId(
            @AuthenticationPrincipal UUID userId,
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir
    ) {

        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Invalid pagination parameters."
            );
        }

        Set<String> allowedSortFields = Set.of(
                "createdAt",
                "updatedAt",
                "totalAmount",
                "status"
        );

        if (!allowedSortFields.contains(sortBy)) {
            throw new IllegalArgumentException(
                    "Invalid sort field: " + sortBy
            );
        }

        Sort.Direction direction = Sort.Direction.fromString(sortDir);

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(direction, sortBy)
        );

        return orderService.getOrdersByUserId(
                userId,
                status,
                pageable
        );
    }

    @PatchMapping("/{orderId}/cancel")
    public OrderResponse cancelOrder(
            @PathVariable UUID orderId,
            @AuthenticationPrincipal UUID userId
    ) {
        return orderService.cancelOrder(orderId, userId);
    }

    @PatchMapping("/{orderId}/status")
    public ResponseEntity<OrderResponse> updateOrderStatus(
            @PathVariable UUID orderId,
            @AuthenticationPrincipal UUID adminUserId,
            @Valid @RequestBody UpdateOrderStatusRequest request
    ) {
        OrderResponse response = orderService.updateOrderStatus(
                orderId,
                request.status(),
                adminUserId
        );

        return ResponseEntity.ok(response);
    }


    @GetMapping("/admin")
    public ResponseEntity<Page<OrderResponse>> getAllOrders(
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir
    ) {

        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Invalid pagination parameters"
            );
        }

        Set<String> allowedSortFields = Set.of(
                "createdAt",
                "updatedAt",
                "totalAmount",
                "status"
        );

        if (!allowedSortFields.contains(sortBy)) {
            throw new IllegalArgumentException(
                    "Invalid sort field: " + sortBy
            );
        }

        Sort.Direction direction = Sort.Direction.fromString(sortDir);

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(direction, sortBy)
        );

        Page<OrderResponse> orders =
                orderService.getAllOrders(status, pageable);

        return ResponseEntity.ok(orders);
    }


    @GetMapping("/{orderId}/history")
    public ResponseEntity<Page<OrderStatusHistoryResponse>> getOrderStatusHistory(
            @PathVariable UUID orderId,
            @AuthenticationPrincipal UUID userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Pageable pageable = createHistoryPageable(page, size);

        return ResponseEntity.ok(
                orderService.getOrderStatusHistory(orderId, userId, pageable)
        );
    }


    @GetMapping("/admin/{orderId}/history")
    public ResponseEntity<Page<OrderStatusHistoryResponse>> getAdminOrderStatusHistory(
            @PathVariable UUID orderId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Pageable pageable = createHistoryPageable(page, size);

        return ResponseEntity.ok(
                orderService.getAdminOrderStatusHistory(orderId, pageable)
        );
    }

    private Pageable createHistoryPageable(int page, int size) {

        if (page < 0) {
            throw new IllegalArgumentException("Page number cannot be negative");
        }

        if (size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Page size must be between 1 and 100"
            );
        }

        return PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.ASC, "changedAt")
        );
    }

}
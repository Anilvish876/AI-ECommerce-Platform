package com.anil.ecommerce.orderservice.repository;

import com.anil.ecommerce.orderservice.entity.Order;
import com.anil.ecommerce.orderservice.enums.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface OrderRepository extends JpaRepository<Order, UUID> {

    Page<Order> findAllByUserId(UUID userId, Pageable pageable);

    Page<Order> findAllByUserIdAndStatus(
            UUID userId,
            OrderStatus status,
            Pageable pageable
    );

    Optional<Order> findByIdAndUserId(UUID orderId, UUID userId);

    Page<Order> findAllByStatus(OrderStatus status, Pageable pageable);
}
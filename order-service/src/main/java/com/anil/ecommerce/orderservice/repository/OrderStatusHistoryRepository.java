
package com.anil.ecommerce.orderservice.repository;

import com.anil.ecommerce.orderservice.entity.OrderStatusHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface OrderStatusHistoryRepository
        extends JpaRepository<OrderStatusHistory, UUID> {

    List<OrderStatusHistory> findAllByOrderIdOrderByChangedAtAsc(
            UUID orderId
    );

    Page<OrderStatusHistory> findAllByOrderId(
            UUID orderId,
            Pageable pageable
    );
}

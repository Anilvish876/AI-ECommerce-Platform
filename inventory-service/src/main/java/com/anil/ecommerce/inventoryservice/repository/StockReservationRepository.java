
package com.anil.ecommerce.inventoryservice.repository;

import com.anil.ecommerce.inventoryservice.entity.StockReservation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface StockReservationRepository
        extends JpaRepository<StockReservation, UUID> {

    Optional<StockReservation> findByOrderIdAndProductId(
            UUID orderId,
            UUID productId
    );

    List<StockReservation> findAllByOrderId(UUID orderId);

    boolean existsByOrderIdAndProductId(
            UUID orderId,
            UUID productId
    );
}

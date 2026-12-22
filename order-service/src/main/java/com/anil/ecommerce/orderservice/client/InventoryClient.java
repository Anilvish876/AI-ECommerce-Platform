package com.anil.ecommerce.orderservice.client;

import com.anil.ecommerce.orderservice.dto.ReserveStockRequest;
import com.anil.ecommerce.orderservice.dto.StockReservationResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import com.anil.ecommerce.feignconfig.InventoryFeignConfig;

import java.util.UUID;

@FeignClient(
        name = "inventory-service",
        configuration = InventoryFeignConfig.class
)
public interface InventoryClient {

    @PostMapping("/api/v1/inventory/{productId}/reservations")
    StockReservationResponse reserveStock(
            @PathVariable("productId") UUID productId,
            @RequestBody ReserveStockRequest request
    );

    @PostMapping("/api/v1/inventory/{productId}/reservations/{orderId}/confirm")
    StockReservationResponse confirmStock(
            @PathVariable("productId") UUID productId,
            @PathVariable("orderId") UUID orderId
    );

    @DeleteMapping(
            "/api/v1/inventory/{productId}/reservations/{orderId}"
    )
    StockReservationResponse releaseStock(
            @PathVariable("productId") UUID productId,
            @PathVariable("orderId") UUID orderId
    );
}
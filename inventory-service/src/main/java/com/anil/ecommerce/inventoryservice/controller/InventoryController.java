
package com.anil.ecommerce.inventoryservice.controller;

import com.anil.ecommerce.inventoryservice.dto.CreateInventoryRequest;
import com.anil.ecommerce.inventoryservice.dto.InventoryResponse;
import com.anil.ecommerce.inventoryservice.dto.UpdateStockRequest;
import com.anil.ecommerce.inventoryservice.service.InventoryService;
import com.anil.ecommerce.inventoryservice.dto.ReserveStockRequest;
import com.anil.ecommerce.inventoryservice.dto.StockReservationResponse;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    // Create inventory for a product
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<InventoryResponse> createInventory(
            @Valid @RequestBody CreateInventoryRequest request) {

        InventoryResponse response =
                inventoryService.createInventory(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Get inventory by product ID
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @GetMapping("/{productId}")
    public ResponseEntity<InventoryResponse> getInventory(
            @PathVariable UUID productId) {

        return ResponseEntity.ok(
                inventoryService.getInventory(productId)
        );
    }

    // Add stock
    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{productId}/stock/add")
    public ResponseEntity<InventoryResponse> addStock(
            @PathVariable UUID productId,
            @Valid @RequestBody UpdateStockRequest request) {

        return ResponseEntity.ok(
                inventoryService.addStock(productId, request)
        );
    }

    // Remove stock
    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{productId}/stock/remove")
    public ResponseEntity<InventoryResponse> removeStock(
            @PathVariable UUID productId,
            @Valid @RequestBody UpdateStockRequest request) {

        return ResponseEntity.ok(
                inventoryService.removeStock(productId, request)
        );
    }


    @PostMapping("/{productId}/reservations")
    @PreAuthorize("hasAnyRole('ADMIN', 'SERVICE')")
    public ResponseEntity<StockReservationResponse> reserveStock(
            @PathVariable UUID productId,
            @Valid @RequestBody ReserveStockRequest request) {

        StockReservationResponse response =
                inventoryService.reserveStock(productId, request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }


    @DeleteMapping("/{productId}/reservations/{orderId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SERVICE')")
    public ResponseEntity<StockReservationResponse> releaseStock(
            @PathVariable UUID productId,
            @PathVariable UUID orderId) {

        StockReservationResponse response =
                inventoryService.releaseStock(productId, orderId);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/{productId}/reservations/{orderId}/confirm")
    @PreAuthorize("hasAnyRole('ADMIN', 'SERVICE')")
    public ResponseEntity<StockReservationResponse> confirmStock(
            @PathVariable UUID productId,
            @PathVariable UUID orderId) {

        StockReservationResponse response =
                inventoryService.confirmStock(productId, orderId);

        return ResponseEntity.ok(response);
    }


}

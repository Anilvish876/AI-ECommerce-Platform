
package com.anil.ecommerce.inventoryservice.service;

import com.anil.ecommerce.inventoryservice.dto.CreateInventoryRequest;
import com.anil.ecommerce.inventoryservice.dto.InventoryResponse;
import com.anil.ecommerce.inventoryservice.dto.UpdateStockRequest;
import com.anil.ecommerce.inventoryservice.entity.Inventory;
import com.anil.ecommerce.inventoryservice.exception.*;
import com.anil.ecommerce.inventoryservice.repository.InventoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.anil.ecommerce.inventoryservice.dto.ReserveStockRequest;
import com.anil.ecommerce.inventoryservice.dto.StockReservationResponse;
import com.anil.ecommerce.inventoryservice.entity.ReservationStatus;
import com.anil.ecommerce.inventoryservice.entity.StockReservation;
import com.anil.ecommerce.inventoryservice.repository.StockReservationRepository;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.NoSuchElementException;
import java.util.UUID;

@Service
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final StockReservationRepository stockReservationRepository;

    public InventoryService(
            InventoryRepository inventoryRepository,
            StockReservationRepository stockReservationRepository) {

        this.inventoryRepository = inventoryRepository;
        this.stockReservationRepository = stockReservationRepository;
    }

    @Transactional
    public InventoryResponse createInventory(CreateInventoryRequest request) {

        if (inventoryRepository.existsByProductId(request.productId())) {
            throw new InventoryAlreadyExistsException(
                    "Inventory already exists for product: " + request.productId()
            );
        }

        Inventory inventory = new Inventory();
        inventory.setProductId(request.productId());
        inventory.setTotalQuantity(request.totalQuantity());
        inventory.setReservedQuantity(0);

        try {
            Inventory savedInventory = inventoryRepository.saveAndFlush(inventory);
            return mapToResponse(savedInventory);
        } catch (DataIntegrityViolationException exception) {
            throw new InventoryAlreadyExistsException(
                    "Inventory already exists for product: " + request.productId()
            );
        }
    }

    @Transactional(readOnly = true)
    public InventoryResponse getInventory(UUID productId) {

        Inventory inventory = inventoryRepository.findByProductId(productId)
                .orElseThrow(() -> new InventoryNotFoundException(
                "Inventory not found for product: " + productId
        ));

        return mapToResponse(inventory);
    }

    @Transactional(readOnly = true)
    private Inventory getInventoryEntityForUpdate(UUID productId) {

        return inventoryRepository.findByProductIdForUpdate(productId)
                .orElseThrow(() -> new InventoryNotFoundException(
                        "Inventory not found for product: " + productId
                ));
    }


    @Transactional
    public InventoryResponse addStock(
            UUID productId,
            UpdateStockRequest request) {

        Inventory inventory = getInventoryEntityForUpdate(productId);

        int updatedQuantity = Math.addExact(
                inventory.getTotalQuantity(),
                request.quantity()
        );

        inventory.setTotalQuantity(updatedQuantity);

        Inventory savedInventory = inventoryRepository.save(inventory);

        return mapToResponse(savedInventory);
    }



    @Transactional
    public InventoryResponse removeStock(
            UUID productId,
            UpdateStockRequest request) {

        Inventory inventory = getInventoryEntityForUpdate(productId);

        if (inventory.getAvailableQuantity() < request.quantity()) {
            throw new InsufficientStockException(
                    "Insufficient available stock for product: " + productId
            );
        }

        inventory.setTotalQuantity(
                inventory.getTotalQuantity() - request.quantity()
        );

        Inventory savedInventory = inventoryRepository.save(inventory);

        return mapToResponse(savedInventory);
    }


    private Inventory getInventoryEntity(UUID productId) {

        return inventoryRepository.findByProductId(productId)
                .orElseThrow(() -> new InventoryNotFoundException(
                "Inventory not found for product: " + productId
        ));
    }

    private InventoryResponse mapToResponse(Inventory inventory) {

        return new InventoryResponse(
                inventory.getId(),
                inventory.getProductId(),
                inventory.getTotalQuantity(),
                inventory.getReservedQuantity(),
                inventory.getAvailableQuantity(),
                inventory.getCreatedAt(),
                inventory.getUpdatedAt()
        );
    }


    @Transactional
    public StockReservationResponse reserveStock(
            UUID productId,
            ReserveStockRequest request) {

        // 1. Lock the inventory record before checking availability.
        Inventory inventory = inventoryRepository
                .findByProductIdForUpdate(productId)
                .orElseThrow(() -> new InventoryNotFoundException(
                        "Inventory not found for product: " + productId
                ));

        // 2. Check whether this order already has a reservation.
        var existingReservation = stockReservationRepository
                .findByOrderIdAndProductId(request.orderId(), productId);

        if (existingReservation.isPresent()) {

            StockReservation reservation = existingReservation.get();

            // Same request repeated: return the existing reservation.
            if (reservation.getStatus() == ReservationStatus.RESERVED
                    && reservation.getQuantity().equals(request.quantity())) {

                return mapToReservationResponse(reservation);
            }

            throw new ReservationConflictException(
                    "A reservation already exists for this order and product."
            );
        }

        // 3. Check available stock.
        if (inventory.getAvailableQuantity() < request.quantity()) {
            throw new InsufficientStockException(
                    "Insufficient stock available for product: " + productId
            );
        }

        // 4. Increase reserved quantity.
        inventory.setReservedQuantity(
                Math.addExact(
                        inventory.getReservedQuantity(),
                        request.quantity()
                )
        );

        inventoryRepository.save(inventory);

        // 5. Create reservation record.
        StockReservation reservation = new StockReservation();
        reservation.setOrderId(request.orderId());
        reservation.setProductId(productId);
        reservation.setQuantity(request.quantity());
        reservation.setStatus(ReservationStatus.RESERVED);

        StockReservation savedReservation =
                stockReservationRepository.save(reservation);

        return mapToReservationResponse(savedReservation);
    }

    private StockReservationResponse mapToReservationResponse(
            StockReservation reservation) {

        return new StockReservationResponse(
                reservation.getId(),
                reservation.getOrderId(),
                reservation.getProductId(),
                reservation.getQuantity(),
                reservation.getStatus(),
                reservation.getCreatedAt(),
                reservation.getUpdatedAt()
        );
    }


    @Transactional
    public StockReservationResponse releaseStock(
            UUID productId,
            UUID orderId) {

        // 1. Lock the inventory record.
        Inventory inventory = inventoryRepository
                .findByProductIdForUpdate(productId)
                .orElseThrow(() -> new InventoryNotFoundException(
                        "Inventory not found for product: " + productId
                ));

        // 2. Find the reservation.
        StockReservation reservation = stockReservationRepository
                .findByOrderIdAndProductId(orderId, productId)
                .orElseThrow(() -> new ReservationNotFoundException(
                        "Reservation not found for order: " + orderId
                ));

        // 3. If already released, return the existing result.
        if (reservation.getStatus() == ReservationStatus.RELEASED) {
            return mapToReservationResponse(reservation);
        }

        // 4. A confirmed reservation cannot be released.
        if (reservation.getStatus() == ReservationStatus.CONFIRMED) {
            throw new ReservationConflictException(
                    "Confirmed reservation cannot be released."
            );
        }

        // 5. Reduce reserved quantity.
        if (inventory.getReservedQuantity() < reservation.getQuantity()) {
            throw new IllegalStateException(
                    "Reserved quantity is inconsistent for product: " + productId
            );
        }

        inventory.setReservedQuantity(
                inventory.getReservedQuantity() - reservation.getQuantity()
        );

        // 6. Update reservation status.
        reservation.setStatus(ReservationStatus.RELEASED);

        inventoryRepository.save(inventory);

        StockReservation savedReservation =
                stockReservationRepository.save(reservation);

        return mapToReservationResponse(savedReservation);
    }


    @Transactional
    public StockReservationResponse confirmStock(
            UUID productId,
            UUID orderId) {

        // 1. Lock the inventory record.
        Inventory inventory = inventoryRepository
                .findByProductIdForUpdate(productId)
                .orElseThrow(() -> new InventoryNotFoundException(
                        "Inventory not found for product: " + productId
                ));

        // 2. Find the reservation.
        StockReservation reservation = stockReservationRepository
                .findByOrderIdAndProductId(orderId, productId)
                .orElseThrow(() -> new ReservationNotFoundException(
                        "Reservation not found for order: " + orderId
                ));

        // 3. If already confirmed, return existing result.
        if (reservation.getStatus() == ReservationStatus.CONFIRMED) {
            return mapToReservationResponse(reservation);
        }

        // 4. A released reservation cannot be confirmed.
        if (reservation.getStatus() == ReservationStatus.RELEASED) {
            throw new ReservationConflictException(
                    "Released reservation cannot be confirmed."
            );
        }

        if (inventory.getReservedQuantity() < reservation.getQuantity()
                || inventory.getTotalQuantity() < reservation.getQuantity()) {

            throw new IllegalStateException(
                    "Inventory quantities are inconsistent for product: " + productId
            );
        }

        // 5. Reduce total and reserved quantities.
        inventory.setTotalQuantity(
                inventory.getTotalQuantity() - reservation.getQuantity()
        );

        inventory.setReservedQuantity(
                inventory.getReservedQuantity() - reservation.getQuantity()
        );

        // 6. Update reservation status.
        reservation.setStatus(ReservationStatus.CONFIRMED);

        inventoryRepository.save(inventory);

        StockReservation savedReservation =
                stockReservationRepository.save(reservation);

        return mapToReservationResponse(savedReservation);
    }



}

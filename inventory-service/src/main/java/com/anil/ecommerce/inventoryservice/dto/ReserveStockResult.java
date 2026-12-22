package com.anil.ecommerce.inventoryservice.dto;

public record ReserveStockResult(
        StockReservationResponse reservation,
        boolean created
) {}
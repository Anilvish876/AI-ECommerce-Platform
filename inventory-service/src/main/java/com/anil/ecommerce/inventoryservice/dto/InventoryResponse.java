
package com.anil.ecommerce.inventoryservice.dto;

import java.time.Instant;
import java.util.UUID;

public record InventoryResponse(

        UUID id,

        UUID productId,

        Integer totalQuantity,

        Integer reservedQuantity,

        Integer availableQuantity,

        Instant createdAt,

        Instant updatedAt

) {
}

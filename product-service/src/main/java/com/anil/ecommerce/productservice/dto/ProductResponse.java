
package com.anil.ecommerce.productservice.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record ProductResponse(

        UUID id,
        String name,
        String description,
        String sku,
        BigDecimal price,
        String category,
        String brand,
        Boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt

) {
}

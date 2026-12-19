
package com.anil.ecommerce.productservice.dto;

import com.anil.ecommerce.productservice.entity.Product;

public class ProductMapper {

    // Convert ProductRequest DTO into Product Entity
    public static Product toEntity(ProductRequest request) {

        Product product = new Product();

        product.setName(request.name());
        product.setDescription(request.description());
        product.setSku(request.sku());
        product.setPrice(request.price());
        product.setCategory(request.category());
        product.setBrand(request.brand());

        // If active is not provided, default to true
        product.setActive(
                request.active() != null ? request.active() : true
        );

        return product;
    }

    // Convert Product Entity into ProductResponse DTO
    public static ProductResponse toResponse(Product product) {

        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getSku(),
                product.getPrice(),
                product.getCategory(),
                product.getBrand(),
                product.getActive(),
                product.getCreatedAt(),
                product.getUpdatedAt()
        );
    }
}

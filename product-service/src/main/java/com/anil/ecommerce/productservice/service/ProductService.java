
package com.anil.ecommerce.productservice.service;

import com.anil.ecommerce.productservice.dto.ProductMapper;
import com.anil.ecommerce.productservice.dto.ProductRequest;
import com.anil.ecommerce.productservice.dto.ProductResponse;
import com.anil.ecommerce.productservice.entity.Product;
import com.anil.ecommerce.productservice.exception.DuplicateResourceException;
import com.anil.ecommerce.productservice.exception.ResourceNotFoundException;
import com.anil.ecommerce.productservice.repository.ProductRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import com.anil.ecommerce.productservice.specification.ProductSpecification;
import org.springframework.data.jpa.domain.Specification;
import java.math.BigDecimal;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    // Create Product
    public ProductResponse createProduct(ProductRequest request) {

        if (productRepository.existsBySku(request.sku())) {
            throw new DuplicateResourceException(
                    "Product already exists with SKU: " + request.sku()
            );
        }

        Product product = ProductMapper.toEntity(request);

        Product savedProduct = productRepository.save(product);

        return ProductMapper.toResponse(savedProduct);
    }

    // Get All Products
    @Transactional(readOnly = true)
    public List<ProductResponse> getAllProducts() {

        return productRepository.findAll()
                .stream()
                .map(ProductMapper::toResponse)
                .toList();
    }

    // Get Product By ID
    @Transactional(readOnly = true)
    public ProductResponse getProductById(UUID id) {

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product not found with ID: " + id
                ));

        return ProductMapper.toResponse(product);
    }

    // Get Product By SKU
    @Transactional(readOnly = true)
    public ProductResponse getProductBySku(String sku) {

        Product product = productRepository.findBySku(sku)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product not found with SKU: " + sku
                ));

        return ProductMapper.toResponse(product);
    }

    // Update Product
    public ProductResponse updateProduct(UUID id, ProductRequest request) {

        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product not found with ID: " + id
                ));

        if (!existingProduct.getSku().equals(request.sku())
                && productRepository.existsBySku(request.sku())) {

            throw new DuplicateResourceException(
                    "Product already exists with SKU: " + request.sku()
            );
        }

        existingProduct.setName(request.name());
        existingProduct.setDescription(request.description());
        existingProduct.setSku(request.sku());
        existingProduct.setPrice(request.price());
        existingProduct.setCategory(request.category());
        existingProduct.setBrand(request.brand());

        if (request.active() != null) {
            existingProduct.setActive(request.active());
        }

        Product updatedProduct = productRepository.save(existingProduct);

        return ProductMapper.toResponse(updatedProduct);
    }

    // Delete Product
    public void deleteProduct(UUID id) {

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product not found with ID: " + id
                ));

        productRepository.delete(product);
    }


    @Transactional(readOnly = true)
    public Page<ProductResponse> getAllProducts(
            int page,
            int size,
            String sortBy,
            String sortDir) {

        // Validate pagination parameters
        if (page < 0) {
            throw new IllegalArgumentException(
                    "Page number cannot be negative"
            );
        }

        if (size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Page size must be between 1 and 100"
            );
        }

        // Validate sorting direction
        Sort.Direction direction;

        try {
            direction = Sort.Direction.fromString(sortDir);
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException(
                    "Sort direction must be either ASC or DESC"
            );
        }

        // Allow only supported entity properties
        if (!List.of("name", "price", "category", "createdAt")
                .contains(sortBy)) {
            throw new IllegalArgumentException(
                    "Invalid sort field: " + sortBy
            );
        }

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(direction, sortBy)
        );

        return productRepository.findAll(pageable)
                .map(ProductMapper::toResponse);
    }


    @Transactional(readOnly = true)
    public Page<ProductResponse> searchProducts(
            String name,
            String category,
            String brand,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Boolean active,
            int page,
            int size,
            String sortBy,
            String sortDir) {

        if (minPrice != null && maxPrice != null
                && minPrice.compareTo(maxPrice) > 0) {
            throw new IllegalArgumentException(
                    "Minimum price cannot be greater than maximum price"
            );
        }

        if (page < 0) {
            throw new IllegalArgumentException(
                    "Page number cannot be negative"
            );
        }

        if (size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Page size must be between 1 and 100"
            );
        }

        if (!List.of("name", "price", "category", "createdAt")
                .contains(sortBy)) {
            throw new IllegalArgumentException(
                    "Invalid sort field: " + sortBy
            );
        }

        Sort.Direction direction;
        try {
            direction = Sort.Direction.fromString(sortDir);
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException(
                    "Sort direction must be either ASC or DESC"
            );
        }

        Specification<Product> specification = Specification
                .where(ProductSpecification.hasName(name))
                .and(ProductSpecification.hasCategory(category))
                .and(ProductSpecification.hasBrand(brand))
                .and(ProductSpecification.hasMinPrice(minPrice))
                .and(ProductSpecification.hasMaxPrice(maxPrice))
                .and(ProductSpecification.isActive(active));

        Pageable pageable = PageRequest.of(
                page, size, Sort.by(direction, sortBy)
        );

        return productRepository.findAll(specification, pageable)
                .map(ProductMapper::toResponse);
    }

}

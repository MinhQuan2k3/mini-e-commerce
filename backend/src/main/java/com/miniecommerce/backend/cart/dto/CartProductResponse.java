package com.miniecommerce.backend.cart.dto;

import com.miniecommerce.backend.product.entity.Product;
import com.miniecommerce.backend.product.entity.ProductStatus;

import java.math.BigDecimal;

public record CartProductResponse(
        Long id,
        String sku,
        String name,
        BigDecimal price,
        Integer stockQuantity,
        ProductStatus status
) {

    public static CartProductResponse fromEntity(Product product) {
        return new CartProductResponse(
                product.getId(),
                product.getSku(),
                product.getName(),
                product.getPrice(),
                product.getStockQuantity(),
                product.getStatus()
        );
    }
}

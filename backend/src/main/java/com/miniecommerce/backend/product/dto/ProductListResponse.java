package com.miniecommerce.backend.product.dto;

import com.miniecommerce.backend.category.entity.Category;
import com.miniecommerce.backend.product.entity.Product;
import com.miniecommerce.backend.product.entity.ProductStatus;

import java.math.BigDecimal;

public record ProductListResponse(
        Long id,
        String sku,
        String name,
        String description,
        BigDecimal price,
        Integer stockQuantity,
        String imageUrl,
        CategoryResponse category,
        ProductStatus status
) {

    public static ProductListResponse fromEntity(Product product) {
        return new ProductListResponse(
                product.getId(),
                product.getSku(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getStockQuantity(),
                product.getImageUrl(),
                CategoryResponse.fromEntity(product.getCategory()),
                product.getStatus()
        );
    }

    public record CategoryResponse(
            Long id,
            String name
    ) {

        public static CategoryResponse fromEntity(Category category) {
            return new CategoryResponse(
                    category.getId(),
                    category.getName()
            );
        }
    }
}

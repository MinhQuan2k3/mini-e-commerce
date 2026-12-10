package com.miniecommerce.backend.order.dto;

import com.miniecommerce.backend.order.entity.OrderItem;

import java.math.BigDecimal;

public record OrderItemResponse(
        Long id,
        Long productId,
        String productNameSnapshot,
        String skuSnapshot,
        BigDecimal unitPrice,
        Integer quantity,
        BigDecimal itemTotal
) {

    public static OrderItemResponse from(OrderItem orderItem) {
        return new OrderItemResponse(
                orderItem.getId(),
                orderItem.getProduct().getId(),
                orderItem.getProductNameSnapshot(),
                orderItem.getSkuSnapshot(),
                orderItem.getUnitPrice(),
                orderItem.getQuantity(),
                orderItem.getItemTotal()
        );
    }
}

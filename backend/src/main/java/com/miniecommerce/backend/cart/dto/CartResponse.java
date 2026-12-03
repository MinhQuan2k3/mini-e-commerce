package com.miniecommerce.backend.cart.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record CartResponse(
        Long id,
        List<CartItemResponse> items,
        BigDecimal totalAmount,
        boolean checkoutAllowed,
        LocalDateTime updatedAt
) {
}

package com.miniecommerce.backend.cart.dto;

import java.math.BigDecimal;

public record CartItemMutationResponse(
        Long productId,
        Integer quantity,
        BigDecimal subtotal
) {
}

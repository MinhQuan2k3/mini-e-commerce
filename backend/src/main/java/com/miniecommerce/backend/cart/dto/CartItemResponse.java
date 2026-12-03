package com.miniecommerce.backend.cart.dto;

import com.miniecommerce.backend.cart.entity.CartItem;

import java.math.BigDecimal;

public record CartItemResponse(
        Long id,
        CartProductResponse product,
        Integer quantity,
        BigDecimal subtotal,
        boolean available,
        CartItemUnavailableReason unavailableReason
) {

    public static CartItemResponse fromEntity(
            CartItem cartItem,
            boolean available,
            CartItemUnavailableReason unavailableReason
    ) {
        BigDecimal subtotal = cartItem.getProduct()
                .getPrice()
                .multiply(BigDecimal.valueOf(cartItem.getQuantity()));

        return new CartItemResponse(
                cartItem.getId(),
                CartProductResponse.fromEntity(cartItem.getProduct()),
                cartItem.getQuantity(),
                subtotal,
                available,
                unavailableReason
        );
    }
}

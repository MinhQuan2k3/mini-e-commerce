package com.miniecommerce.backend.cart.controller;

import com.miniecommerce.backend.auth.dto.AuthUserResponse;
import com.miniecommerce.backend.auth.service.AuthService;
import com.miniecommerce.backend.cart.dto.AddToCartRequest;
import com.miniecommerce.backend.cart.dto.CartItemMutationResponse;
import com.miniecommerce.backend.cart.dto.CartResponse;
import com.miniecommerce.backend.cart.dto.UpdateCartItemRequest;
import com.miniecommerce.backend.cart.service.CartService;
import com.miniecommerce.backend.common.response.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/cart")
public class CartController {

    private final CartService cartService;
    private final AuthService authService;

    public CartController(
            CartService cartService,
            AuthService authService
    ) {
        this.cartService = cartService;
        this.authService = authService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<CartResponse>> getCart(
            @AuthenticationPrincipal Jwt jwt
    ) {
        Long customerId = getCurrentCustomerId(jwt);

        CartResponse response = cartService.getCart(customerId);

        return ResponseEntity.ok(
                ApiResponse.success("Cart retrieved successfully", response)
        );
    }

    @PostMapping("/items")
    public ResponseEntity<ApiResponse<CartItemMutationResponse>> addProduct(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody AddToCartRequest request
    ) {
        Long customerId = getCurrentCustomerId(jwt);

        CartItemMutationResponse response = cartService.addProduct(
                customerId,
                request
        );

        return ResponseEntity.ok(
                ApiResponse.success("Product added to cart successfully", response)
        );
    }

    @PutMapping("/items/{productId}")
    public ResponseEntity<ApiResponse<CartItemMutationResponse>> updateCartItem(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long productId,
            @Valid @RequestBody UpdateCartItemRequest request
    ) {
        Long customerId = getCurrentCustomerId(jwt);

        CartItemMutationResponse response = cartService.updateCartItem(
                customerId,
                productId,
                request
        );

        return ResponseEntity.ok(
                ApiResponse.success("Cart item updated successfully", response)
        );
    }

    @DeleteMapping("/items/{productId}")
    public ResponseEntity<Void> removeCartItem(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long productId
    ) {
        Long customerId = getCurrentCustomerId(jwt);

        cartService.removeCartItem(customerId, productId);

        return ResponseEntity.noContent().build();
    }

    private Long getCurrentCustomerId(Jwt jwt) {
        AuthUserResponse currentUser = authService.getCurrentUser(
                jwt.getSubject()
        );

        return currentUser.id();
    }
}

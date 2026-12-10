package com.miniecommerce.backend.order.controller;

import com.miniecommerce.backend.auth.dto.AuthUserResponse;
import com.miniecommerce.backend.auth.service.AuthService;
import com.miniecommerce.backend.common.response.ApiResponse;
import com.miniecommerce.backend.order.dto.CheckoutRequest;
import com.miniecommerce.backend.order.dto.CheckoutResponse;
import com.miniecommerce.backend.order.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;
    private final AuthService authService;

    public OrderController(
            OrderService orderService,
            AuthService authService
    ) {
        this.orderService = orderService;
        this.authService = authService;
    }

    @PostMapping("/checkout")
    public ResponseEntity<ApiResponse<CheckoutResponse>> checkout(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CheckoutRequest request
    ) {
        Long customerId = getCurrentCustomerId(jwt);

        CheckoutResponse response = orderService.checkout(
                customerId,
                request
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.success(
                        "Order created successfully",
                        response
                )
        );
    }

    private Long getCurrentCustomerId(Jwt jwt) {
        AuthUserResponse currentUser = authService.getCurrentUser(
                jwt.getSubject()
        );

        return currentUser.id();
    }
}

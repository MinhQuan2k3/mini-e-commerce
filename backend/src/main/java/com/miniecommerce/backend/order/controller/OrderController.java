package com.miniecommerce.backend.order.controller;

import com.miniecommerce.backend.auth.dto.AuthUserResponse;
import com.miniecommerce.backend.auth.service.AuthService;
import com.miniecommerce.backend.common.response.ApiResponse;
import com.miniecommerce.backend.common.response.PageResponse;
import com.miniecommerce.backend.order.dto.CheckoutRequest;
import com.miniecommerce.backend.order.dto.CheckoutResponse;
import com.miniecommerce.backend.order.dto.OrderDetailResponse;
import com.miniecommerce.backend.order.dto.OrderHistoryResponse;
import com.miniecommerce.backend.order.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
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

    @GetMapping("/my-orders")
    public ResponseEntity<ApiResponse<PageResponse<OrderHistoryResponse>>> getMyOrders(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) String sort,
            @RequestParam(required = false) String direction
    ) {
        Long customerId = getCurrentCustomerId(jwt);

        PageResponse<OrderHistoryResponse> response =
                orderService.getMyOrders(
                        customerId,
                        status,
                        page,
                        size,
                        sort,
                        direction
                );

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Orders retrieved successfully",
                        response
                )
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<OrderDetailResponse>> getOrderById(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long id
    ) {
        Long customerId = getCurrentCustomerId(jwt);

        OrderDetailResponse response = orderService.getOrderById(
                customerId,
                id
        );

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Order retrieved successfully",
                        response
                )
        );
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<ApiResponse<OrderDetailResponse>> cancelOrder(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long id
    ) {
        Long customerId = getCurrentCustomerId(jwt);

        OrderDetailResponse response = orderService.cancelOrder(
                customerId,
                id
        );

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Order cancelled successfully",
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

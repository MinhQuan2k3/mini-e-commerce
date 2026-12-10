package com.miniecommerce.backend.order.dto;

import com.miniecommerce.backend.order.entity.Order;
import com.miniecommerce.backend.order.entity.OrderItem;
import com.miniecommerce.backend.order.entity.OrderStatus;
import com.miniecommerce.backend.order.entity.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record CheckoutResponse(
        Long id,
        BigDecimal totalAmount,
        String recipientName,
        String phone,
        String address,
        String provinceCity,
        String district,
        String ward,
        OrderStatus orderStatus,
        PaymentStatus paymentStatus,
        LocalDateTime paidAt,
        LocalDateTime createdAt,
        List<CheckoutItemResponse> items
) {

    public static CheckoutResponse from(Order order, List<OrderItem> orderItems) {
        List<CheckoutItemResponse> items = orderItems.stream()
                .map(CheckoutItemResponse::from)
                .toList();

        return new CheckoutResponse(
                order.getId(),
                order.getTotalAmount(),
                order.getRecipientName(),
                order.getPhone(),
                order.getAddress(),
                order.getProvinceCity(),
                order.getDistrict(),
                order.getWard(),
                order.getOrderStatus(),
                order.getPaymentStatus(),
                order.getPaidAt(),
                order.getCreatedAt(),
                items
        );
    }

    public record CheckoutItemResponse(
            Long id,
            Long productId,
            String productNameSnapshot,
            String skuSnapshot,
            BigDecimal unitPrice,
            Integer quantity,
            BigDecimal itemTotal
    ) {

        public static CheckoutItemResponse from(OrderItem orderItem) {
            return new CheckoutItemResponse(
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
}

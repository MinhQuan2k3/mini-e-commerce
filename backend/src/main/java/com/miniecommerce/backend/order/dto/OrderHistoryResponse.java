package com.miniecommerce.backend.order.dto;

import com.miniecommerce.backend.order.entity.Order;
import com.miniecommerce.backend.order.entity.OrderStatus;
import com.miniecommerce.backend.order.entity.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record OrderHistoryResponse(
        Long id,
        BigDecimal totalAmount,
        OrderStatus orderStatus,
        PaymentStatus paymentStatus,
        LocalDateTime paidAt,
        LocalDateTime createdAt
) {

    public static OrderHistoryResponse from(Order order) {
        return new OrderHistoryResponse(
                order.getId(),
                order.getTotalAmount(),
                order.getOrderStatus(),
                order.getPaymentStatus(),
                order.getPaidAt(),
                order.getCreatedAt()
        );
    }
}

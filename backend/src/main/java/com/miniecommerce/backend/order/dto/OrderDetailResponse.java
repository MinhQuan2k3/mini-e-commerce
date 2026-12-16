package com.miniecommerce.backend.order.dto;

import com.miniecommerce.backend.order.entity.Order;
import com.miniecommerce.backend.order.entity.OrderItem;
import com.miniecommerce.backend.order.entity.OrderStatus;
import com.miniecommerce.backend.order.entity.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderDetailResponse(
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
        List<OrderItemResponse> items,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {

    public static OrderDetailResponse from(
            Order order,
            List<OrderItem> orderItems
    ) {
        List<OrderItemResponse> items = orderItems.stream()
                .map(OrderItemResponse::from)
                .toList();

        return new OrderDetailResponse(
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
                items,
                order.getCreatedAt(),
                order.getUpdatedAt()
        );
    }
}

package com.miniecommerce.backend.order.repository;

import com.miniecommerce.backend.order.entity.Order;
import com.miniecommerce.backend.order.entity.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OrderRepository extends JpaRepository<Order, Long> {

    Page<Order> findByCustomerId(Long customerId, Pageable pageable);

    Page<Order> findByCustomerIdAndOrderStatus(
            Long customerId,
            OrderStatus orderStatus,
            Pageable pageable
    );

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
        UPDATE Order o
        SET o.orderStatus = :cancelledStatus,
            o.updatedAt = CURRENT_TIMESTAMP
        WHERE o.id = :orderId
          AND o.customer.id = :customerId
          AND o.orderStatus = :pendingStatus
        """)
    int cancelPendingOrder(
            @Param("orderId") Long orderId,
            @Param("customerId") Long customerId,
            @Param("pendingStatus") OrderStatus pendingStatus,
            @Param("cancelledStatus") OrderStatus cancelledStatus
    );
}

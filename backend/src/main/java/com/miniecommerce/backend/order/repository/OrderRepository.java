package com.miniecommerce.backend.order.repository;

import com.miniecommerce.backend.order.entity.Order;
import com.miniecommerce.backend.order.entity.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {

    Page<Order> findByCustomerId(Long customerId, Pageable pageable);

    Page<Order> findByCustomerIdAndOrderStatus(
            Long customerId,
            OrderStatus orderStatus,
            Pageable pageable
    );
}

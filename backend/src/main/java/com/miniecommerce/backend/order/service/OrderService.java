package com.miniecommerce.backend.order.service;

import com.miniecommerce.backend.cart.entity.Cart;
import com.miniecommerce.backend.cart.entity.CartItem;
import com.miniecommerce.backend.cart.repository.CartItemRepository;
import com.miniecommerce.backend.cart.repository.CartRepository;
import com.miniecommerce.backend.common.exception.ConflictException;
import com.miniecommerce.backend.order.dto.CheckoutRequest;
import com.miniecommerce.backend.order.dto.CheckoutResponse;
import com.miniecommerce.backend.order.entity.Order;
import com.miniecommerce.backend.order.entity.OrderItem;
import com.miniecommerce.backend.order.entity.OrderStatus;
import com.miniecommerce.backend.order.entity.PaymentStatus;
import com.miniecommerce.backend.order.repository.OrderItemRepository;
import com.miniecommerce.backend.order.repository.OrderRepository;
import com.miniecommerce.backend.product.entity.Product;
import com.miniecommerce.backend.product.entity.ProductStatus;
import com.miniecommerce.backend.product.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductRepository productRepository;

    public OrderService(
            CartRepository cartRepository,
            CartItemRepository cartItemRepository,
            OrderRepository orderRepository,
            OrderItemRepository orderItemRepository,
            ProductRepository productRepository
    ) {
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.productRepository = productRepository;
    }

    @Transactional
    public CheckoutResponse checkout(Long customerId, CheckoutRequest request) {
        Cart cart = cartRepository.findByCustomerId(customerId)
                .orElseThrow(() -> new ConflictException("Cart is empty"));

        List<CartItem> cartItems =
                cartItemRepository.findAllByCartIdOrderByIdAsc(cart.getId());

        if (cartItems.isEmpty()) {
            throw new ConflictException("Cart is empty");
        }

        validateCartItems(cartItems);

        BigDecimal totalAmount = calculateTotalAmount(cartItems);

        // Atomically deduct stock for every product.
        deductInventory(cartItems);

        Order order = new Order(
                cart.getCustomer(),
                totalAmount,
                request.recipientName(),
                request.phone(),
                request.address(),
                request.provinceCity(),
                request.district(),
                request.ward(),
                OrderStatus.PENDING,
                PaymentStatus.UNPAID
        );

        Order savedOrder = orderRepository.save(order);

        List<OrderItem> orderItems = cartItems.stream()
                .map(cartItem -> createOrderItem(savedOrder, cartItem))
                .toList();

        List<OrderItem> savedOrderItems =
                orderItemRepository.saveAll(orderItems);

        // Remove cart items only after all inventory deductions succeed.
        cartItemRepository.deleteAll(cartItems);
        cart.markUpdated();

        log.info(
                "Order created: orderId={}, customerId={}, itemCount={}",
                savedOrder.getId(),
                customerId,
                savedOrderItems.size()
        );

        return CheckoutResponse.from(savedOrder, savedOrderItems);
    }

    private void validateCartItems(List<CartItem> cartItems) {
        for (CartItem cartItem : cartItems) {
            Product product = cartItem.getProduct();

            if (product.getStatus() != ProductStatus.ACTIVE) {
                throw new ConflictException(
                        "Product is inactive: " + product.getId()
                );
            }
        }
    }

    private void deductInventory(List<CartItem> cartItems) {
        List<CartItem> sortedCartItems = cartItems.stream()
                .sorted(Comparator.comparing(
                        cartItem -> cartItem.getProduct().getId()
                ))
                .toList();

        for (CartItem cartItem : sortedCartItems) {
            Product product = cartItem.getProduct();

            int updatedRows = productRepository.deductStock(
                    product.getId(),
                    cartItem.getQuantity(),
                    ProductStatus.ACTIVE
            );

            if (updatedRows == 0) {
                throw new ConflictException(
                        "Insufficient stock for product: " + product.getId()
                );
            }
        }
    }

    private BigDecimal calculateTotalAmount(List<CartItem> cartItems) {
        return cartItems.stream()
                .map(cartItem -> cartItem.getProduct()
                        .getPrice()
                        .multiply(BigDecimal.valueOf(cartItem.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private OrderItem createOrderItem(Order order, CartItem cartItem) {
        Product product = cartItem.getProduct();

        BigDecimal unitPrice = product.getPrice();
        Integer quantity = cartItem.getQuantity();
        BigDecimal itemTotal = unitPrice.multiply(BigDecimal.valueOf(quantity));

        return new OrderItem(
                order,
                product,
                product.getName(),
                product.getSku(),
                unitPrice,
                quantity,
                itemTotal
        );
    }
}

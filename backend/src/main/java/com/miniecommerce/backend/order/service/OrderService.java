package com.miniecommerce.backend.order.service;

import com.miniecommerce.backend.cart.entity.Cart;
import com.miniecommerce.backend.cart.entity.CartItem;
import com.miniecommerce.backend.cart.repository.CartItemRepository;
import com.miniecommerce.backend.cart.repository.CartRepository;
import com.miniecommerce.backend.common.exception.BadRequestException;
import com.miniecommerce.backend.common.exception.ConflictException;
import com.miniecommerce.backend.common.exception.ForbiddenException;
import com.miniecommerce.backend.common.exception.ResourceNotFoundException;
import com.miniecommerce.backend.common.response.PageResponse;
import com.miniecommerce.backend.order.dto.CheckoutRequest;
import com.miniecommerce.backend.order.dto.CheckoutResponse;
import com.miniecommerce.backend.order.dto.OrderDetailResponse;
import com.miniecommerce.backend.order.dto.OrderHistoryResponse;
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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
public class OrderService {

    private static final int DEFAULT_PAGE = 0;
    private static final int DEFAULT_SIZE = 10;
    private static final int MAX_SIZE = 50;
    private static final String DEFAULT_SORT = "createdAt";
    private static final String DEFAULT_DIRECTION = "DESC";

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "createdAt",
            "totalAmount"
    );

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

    @Transactional(readOnly = true)
    public PageResponse<OrderHistoryResponse> getMyOrders(
            Long customerId,
            String status,
            Integer page,
            Integer size,
            String sort,
            String direction
    ) {
        int pageNumber = page == null ? DEFAULT_PAGE : page;
        int pageSize = size == null ? DEFAULT_SIZE : size;

        if (pageNumber < 0) {
            throw new BadRequestException(
                    "Page must be greater than or equal to 0"
            );
        }

        if (pageSize <= 0 || pageSize > MAX_SIZE) {
            throw new BadRequestException(
                    "Size must be between 1 and 50"
            );
        }

        String sortField = sort == null
                ? DEFAULT_SORT
                : sort.trim();

        if (!ALLOWED_SORT_FIELDS.contains(sortField)) {
            throw new BadRequestException("Invalid sort field");
        }

        String sortDirection = direction == null
                ? DEFAULT_DIRECTION
                : direction.trim().toUpperCase(Locale.ROOT);

        Sort.Direction sortOrder;

        try {
            sortOrder = Sort.Direction.valueOf(sortDirection);
        } catch (IllegalArgumentException exception) {
            throw new BadRequestException(
                    "Direction must be ASC or DESC"
            );
        }

        OrderStatus orderStatus = parseOrderStatus(status);

        Pageable pageable = PageRequest.of(
                pageNumber,
                pageSize,
                Sort.by(sortOrder, sortField)
        );

        Page<Order> orderPage;

        if (orderStatus == null) {
            orderPage = orderRepository.findByCustomerId(
                    customerId,
                    pageable
            );
        } else {
            orderPage = orderRepository.findByCustomerIdAndOrderStatus(
                    customerId,
                    orderStatus,
                    pageable
            );
        }

        return PageResponse.from(
                orderPage.map(OrderHistoryResponse::from)
        );
    }

    @Transactional(readOnly = true)
    public OrderDetailResponse getOrderById(
            Long customerId,
            Long orderId
    ) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Order not found with id: " + orderId
                ));

        if (!order.getCustomer().getId().equals(customerId)) {
            throw new ForbiddenException(
                    "You do not have permission to access this order"
            );
        }

        List<OrderItem> orderItems =
                orderItemRepository.findAllByOrderIdOrderByIdAsc(orderId);

        return OrderDetailResponse.from(order, orderItems);
    }

    private OrderStatus parseOrderStatus(String status) {
        if (status == null || status.isBlank()) {
            return null;
        }

        try {
            return OrderStatus.valueOf(
                    status.trim().toUpperCase(Locale.ROOT)
            );
        } catch (IllegalArgumentException exception) {
            throw new BadRequestException(
                    "Status must be one of: PENDING, CONFIRMED, SHIPPING, "
                            + "DELIVERED, CANCELLED"
            );
        }
    }

    @Transactional
    public OrderDetailResponse cancelOrder(
            Long customerId,
            Long orderId
    ) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Order not found with id: " + orderId
                ));

        if (!order.getCustomer().getId().equals(customerId)) {
            throw new ForbiddenException(
                    "You do not have permission to cancel this order"
            );
        }

        int updatedRows = orderRepository.cancelPendingOrder(
                orderId,
                customerId,
                OrderStatus.PENDING,
                OrderStatus.CANCELLED
        );

        if (updatedRows != 1) {
            throw new ConflictException(
                    "Only pending orders can be cancelled"
            );
        }

        List<OrderItem> orderItems =
                orderItemRepository.findAllByOrderIdOrderByIdAsc(orderId);

        List<OrderItem> sortedOrderItems = orderItems.stream()
                .sorted(Comparator.comparing(
                        orderItem -> orderItem.getProduct().getId()
                ))
                .toList();

        for (OrderItem orderItem : sortedOrderItems) {
            Long productId = orderItem.getProduct().getId();

            int restoredRows = productRepository.restoreStock(
                    productId,
                    orderItem.getQuantity()
            );

            if (restoredRows != 1) {
                throw new ResourceNotFoundException(
                        "Product not found with id: " + productId
                );
            }
        }

        Order cancelledOrder = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Order not found with id: " + orderId
                ));

        log.info(
                "Order cancelled: orderId={}, customerId={}, itemCount={}",
                orderId,
                customerId,
                orderItems.size()
        );

        return OrderDetailResponse.from(cancelledOrder, orderItems);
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

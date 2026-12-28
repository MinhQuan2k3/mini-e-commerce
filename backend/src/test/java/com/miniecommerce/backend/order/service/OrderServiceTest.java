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
import com.miniecommerce.backend.user.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class OrderServiceTest {

    private static final Long CUSTOMER_ID = 1L;
    private static final Long CART_ID = 10L;
    private static final Long ORDER_ID = 20L;

    private CartRepository cartRepository;
    private CartItemRepository cartItemRepository;
    private OrderRepository orderRepository;
    private OrderItemRepository orderItemRepository;
    private OrderService orderService;
    private ProductRepository productRepository;

    private User customer;
    private Cart cart;

    private CheckoutRequest checkoutRequest;

    @BeforeEach
    void setUp() {
        cartRepository = mock(CartRepository.class);
        cartItemRepository = mock(CartItemRepository.class);
        orderRepository = mock(OrderRepository.class);
        orderItemRepository = mock(OrderItemRepository.class);
        productRepository = mock(ProductRepository.class);

        orderService = new OrderService(
                cartRepository,
                cartItemRepository,
                orderRepository,
                orderItemRepository,
                productRepository
        );

        customer = mock(User.class);
        cart = createCart(CART_ID);

        checkoutRequest = new CheckoutRequest(
                "Nguyen Van A",
                "0912345678",
                "12 Example Street",
                "Ha Noi",
                "Hoan Kiem",
                "Hang Trong"
        );
    }

    @Test
    void shouldCheckoutSuccessfullyWithOneProduct() {
        Product product = createProduct(
                100L,
                ProductStatus.ACTIVE,
                10,
                "25.00",
                "Product A",
                "SKU-A"
        );

        CartItem cartItem = new CartItem(cart, product, 2);

        mockCartWithItems(List.of(cartItem));
        mockOrderPersistence();

        CheckoutResponse response = orderService.checkout(
                CUSTOMER_ID,
                checkoutRequest
        );

        assertEquals(ORDER_ID, response.id());
        assertEquals(new BigDecimal("50.00"), response.totalAmount());

        assertEquals("Nguyen Van A", response.recipientName());
        assertEquals("0912345678", response.phone());

        assertEquals(OrderStatus.PENDING, response.orderStatus());
        assertEquals(PaymentStatus.UNPAID, response.paymentStatus());
        assertNull(response.paidAt());

        assertEquals(1, response.items().size());

        CheckoutResponse.CheckoutItemResponse item =
                response.items().get(0);

        assertEquals(100L, item.productId());
        assertEquals("Product A", item.productNameSnapshot());
        assertEquals("SKU-A", item.skuSnapshot());
        assertEquals(new BigDecimal("25.00"), item.unitPrice());
        assertEquals(2, item.quantity());
        assertEquals(new BigDecimal("50.00"), item.itemTotal());

        verify(orderRepository).save(any(Order.class));
        verify(orderItemRepository).saveAll(anyList());
        verify(cartItemRepository).deleteAll(anyList());

        InOrder inOrder = inOrder(
                productRepository,
                orderRepository,
                orderItemRepository,
                cartItemRepository
        );

        inOrder.verify(productRepository).deductStock(
                100L,
                2,
                ProductStatus.ACTIVE
        );
        inOrder.verify(orderRepository).save(any(Order.class));
        inOrder.verify(orderItemRepository).saveAll(anyList());
        inOrder.verify(cartItemRepository).deleteAll(anyList());
    }

    @Test
    void shouldCalculateTotalAmountCorrectlyWithMultipleProducts() {
        Product firstProduct = createProduct(
                101L,
                ProductStatus.ACTIVE,
                10,
                "10.00",
                "Product A",
                "SKU-A"
        );

        Product secondProduct = createProduct(
                102L,
                ProductStatus.ACTIVE,
                10,
                "20.00",
                "Product B",
                "SKU-B"
        );

        List<CartItem> cartItems = List.of(
                new CartItem(cart, firstProduct, 2),
                new CartItem(cart, secondProduct, 3)
        );

        mockCartWithItems(cartItems);
        mockOrderPersistence();

        CheckoutResponse response = orderService.checkout(
                CUSTOMER_ID,
                checkoutRequest
        );

        assertEquals(new BigDecimal("80.00"), response.totalAmount());
        assertEquals(2, response.items().size());

        assertEquals(
                new BigDecimal("20.00"),
                response.items().get(0).itemTotal()
        );

        assertEquals(
                new BigDecimal("60.00"),
                response.items().get(1).itemTotal()
        );
    }

    @Test
    void shouldThrowConflictExceptionWhenCustomerDoesNotHaveCart() {
        when(cartRepository.findByCustomerId(CUSTOMER_ID))
                .thenReturn(Optional.empty());

        assertThrows(
                ConflictException.class,
                () -> orderService.checkout(
                        CUSTOMER_ID,
                        checkoutRequest
                )
        );

        verify(cartItemRepository, never())
                .findAllByCartIdOrderByIdAsc(any());

        verify(orderRepository, never()).save(any(Order.class));
        verifyNoInteractions(orderItemRepository);
    }

    @Test
    void shouldThrowConflictExceptionWhenCartIsEmpty() {
        mockCartWithItems(List.of());

        assertThrows(
                ConflictException.class,
                () -> orderService.checkout(
                        CUSTOMER_ID,
                        checkoutRequest
                )
        );

        verify(orderRepository, never()).save(any(Order.class));
        verifyNoInteractions(orderItemRepository);
    }

    @Test
    void shouldThrowConflictExceptionWhenCartContainsInactiveProduct() {
        Product product = createProduct(
                100L,
                ProductStatus.INACTIVE,
                10,
                "25.00",
                "Product A",
                "SKU-A"
        );

        mockCartWithItems(List.of(
                new CartItem(cart, product, 2)
        ));

        assertThrows(
                ConflictException.class,
                () -> orderService.checkout(
                        CUSTOMER_ID,
                        checkoutRequest
                )
        );

        verify(orderRepository, never()).save(any(Order.class));
        verifyNoInteractions(orderItemRepository);
        verifyNoInteractions(productRepository);
        verify(cartItemRepository, never()).deleteAll(anyList());
    }

    @Test
    void shouldThrowConflictExceptionWhenInventoryDeductionFails() {
        Product product = createProduct(
                100L,
                ProductStatus.ACTIVE,
                2,
                "25.00",
                "Product A",
                "SKU-A"
        );

        mockCartWithItems(List.of(
                new CartItem(cart, product, 3)
        ));

        assertThrows(
                ConflictException.class,
                () -> orderService.checkout(
                        CUSTOMER_ID,
                        checkoutRequest
                )
        );

        verify(productRepository).deductStock(
                100L,
                3,
                ProductStatus.ACTIVE
        );
        verify(orderRepository, never()).save(any(Order.class));
        verifyNoInteractions(orderItemRepository);
        verify(cartItemRepository, never()).deleteAll(anyList());
    }

    @Test
    void shouldSaveOrderWithCorrectStatusAndCustomer() {
        Product product = createProduct(
                100L,
                ProductStatus.ACTIVE,
                10,
                "25.00",
                "Product A",
                "SKU-A"
        );

        mockCartWithItems(List.of(
                new CartItem(cart, product, 2)
        ));

        mockOrderPersistence();

        orderService.checkout(CUSTOMER_ID, checkoutRequest);

        verify(orderRepository).save(argThat(order ->
                order.getCustomer() == customer
                        && order.getTotalAmount()
                        .equals(new BigDecimal("50.00"))
                        && order.getOrderStatus() == OrderStatus.PENDING
                        && order.getPaymentStatus() == PaymentStatus.UNPAID
                        && order.getPaidAt() == null
                        && order.getRecipientName().equals("Nguyen Van A")
        ));
    }

    @Test
    void shouldSaveOrderItemWithProductSnapshots() {
        Product product = createProduct(
                100L,
                ProductStatus.ACTIVE,
                10,
                "25.00",
                "Product A",
                "SKU-A"
        );

        mockCartWithItems(List.of(
                new CartItem(cart, product, 2)
        ));

        mockOrderPersistence();

        orderService.checkout(CUSTOMER_ID, checkoutRequest);

        verify(orderItemRepository).saveAll(argThat(iterable -> {
            List<OrderItem> orderItems = new ArrayList<>();
            iterable.forEach(orderItems::add);

            return orderItems.size() == 1
                    && orderItems.get(0).getProduct() == product
                    && orderItems.get(0).getProductNameSnapshot()
                    .equals("Product A")
                    && orderItems.get(0).getSkuSnapshot()
                    .equals("SKU-A")
                    && orderItems.get(0).getUnitPrice()
                    .equals(new BigDecimal("25.00"))
                    && orderItems.get(0).getQuantity() == 2
                    && orderItems.get(0).getItemTotal()
                    .equals(new BigDecimal("50.00"));
        }));
    }

    @Test
    void shouldStopCheckoutWhenInventoryDeductionFailsForLaterProduct() {
        Product firstProduct = createProduct(
                101L,
                ProductStatus.ACTIVE,
                10,
                "10.00",
                "Product A",
                "SKU-A"
        );

        Product secondProduct = createProduct(
                102L,
                ProductStatus.ACTIVE,
                10,
                "20.00",
                "Product B",
                "SKU-B"
        );

        List<CartItem> cartItems = List.of(
                new CartItem(cart, secondProduct, 3),
                new CartItem(cart, firstProduct, 2)
        );

        mockCartWithItems(cartItems);

        when(productRepository.deductStock(
                101L,
                2,
                ProductStatus.ACTIVE
        )).thenReturn(1);

        when(productRepository.deductStock(
                102L,
                3,
                ProductStatus.ACTIVE
        )).thenReturn(0);

        assertThrows(
                ConflictException.class,
                () -> orderService.checkout(CUSTOMER_ID, checkoutRequest)
        );

        InOrder inOrder = inOrder(productRepository);

        inOrder.verify(productRepository).deductStock(
                101L,
                2,
                ProductStatus.ACTIVE
        );

        inOrder.verify(productRepository).deductStock(
                102L,
                3,
                ProductStatus.ACTIVE
        );

        verify(orderRepository, never()).save(any(Order.class));
        verifyNoInteractions(orderItemRepository);

        verify(cartItemRepository, never()).deleteAll(anyList());
    }

    @Test
    void shouldGetMyOrdersSuccessfully() {
        Order order = mock(Order.class);

        when(order.getId()).thenReturn(ORDER_ID);
        when(order.getTotalAmount()).thenReturn(new BigDecimal("50.00"));
        when(order.getOrderStatus()).thenReturn(OrderStatus.PENDING);
        when(order.getPaymentStatus()).thenReturn(PaymentStatus.UNPAID);
        when(order.getCreatedAt()).thenReturn(LocalDateTime.now());

        Pageable pageable = PageRequest.of(
                0,
                10,
                Sort.by(Sort.Direction.DESC, "createdAt")
        );

        when(orderRepository.findByCustomerId(
                eq(CUSTOMER_ID),
                any(Pageable.class)
        )).thenReturn(new PageImpl<>(List.of(order), pageable, 1));

        PageResponse<OrderHistoryResponse> response =
                orderService.getMyOrders(
                        CUSTOMER_ID,
                        null,
                        null,
                        null,
                        null,
                        null
                );

        assertEquals(1, response.content().size());
        assertEquals(ORDER_ID, response.content().get(0).id());
        assertEquals(
                new BigDecimal("50.00"),
                response.content().get(0).totalAmount()
        );

        verify(orderRepository).findByCustomerId(
                eq(CUSTOMER_ID),
                any(Pageable.class)
        );

        verify(orderRepository, never()).findByCustomerIdAndOrderStatus(
                anyLong(),
                any(OrderStatus.class),
                any(Pageable.class)
        );
    }

    @Test
    void shouldFilterMyOrdersByStatus() {
        Pageable pageable = PageRequest.of(
                0,
                10,
                Sort.by(Sort.Direction.DESC, "createdAt")
        );

        when(orderRepository.findByCustomerIdAndOrderStatus(
                eq(CUSTOMER_ID),
                eq(OrderStatus.PENDING),
                any(Pageable.class)
        )).thenReturn(new PageImpl<>(List.of(), pageable, 0));

        PageResponse<OrderHistoryResponse> response =
                orderService.getMyOrders(
                        CUSTOMER_ID,
                        "pending",
                        null,
                        null,
                        null,
                        null
                );

        assertTrue(response.content().isEmpty());

        verify(orderRepository).findByCustomerIdAndOrderStatus(
                eq(CUSTOMER_ID),
                eq(OrderStatus.PENDING),
                any(Pageable.class)
        );

        verify(orderRepository, never()).findByCustomerId(
                anyLong(),
                any(Pageable.class)
        );
    }

    @Test
    void shouldRejectInvalidPaginationParameters() {
        assertThrows(
                BadRequestException.class,
                () -> orderService.getMyOrders(
                        CUSTOMER_ID, null, -1, 10, null, null
                )
        );

        assertThrows(
                BadRequestException.class,
                () -> orderService.getMyOrders(
                        CUSTOMER_ID, null, 0, 0, null, null
                )
        );

        assertThrows(
                BadRequestException.class,
                () -> orderService.getMyOrders(
                        CUSTOMER_ID, null, 0, 51, null, null
                )
        );

        verifyNoInteractions(orderRepository);
    }

    @Test
    void shouldRejectInvalidOrderHistoryFilters() {
        assertThrows(
                BadRequestException.class,
                () -> orderService.getMyOrders(
                        CUSTOMER_ID, null, null, null, "invalidField", null
                )
        );

        assertThrows(
                BadRequestException.class,
                () -> orderService.getMyOrders(
                        CUSTOMER_ID, null, null, null, null, "INVALID"
                )
        );

        assertThrows(
                BadRequestException.class,
                () -> orderService.getMyOrders(
                        CUSTOMER_ID, "INVALID", null, null, null, null
                )
        );

        verifyNoInteractions(orderRepository);
    }

    @Test
    void shouldGetOrderDetailSuccessfully() {
        Order order = mock(Order.class);

        when(order.getCustomer()).thenReturn(customer);
        when(customer.getId()).thenReturn(CUSTOMER_ID);
        when(order.getId()).thenReturn(ORDER_ID);
        when(order.getTotalAmount()).thenReturn(new BigDecimal("50.00"));
        when(order.getRecipientName()).thenReturn("Nguyen Van A");
        when(order.getPhone()).thenReturn("0912345678");
        when(order.getAddress()).thenReturn("12 Example Street");
        when(order.getProvinceCity()).thenReturn("Ha Noi");
        when(order.getDistrict()).thenReturn("Hoan Kiem");
        when(order.getWard()).thenReturn("Hang Trong");
        when(order.getOrderStatus()).thenReturn(OrderStatus.PENDING);
        when(order.getPaymentStatus()).thenReturn(PaymentStatus.UNPAID);

        when(orderRepository.findById(ORDER_ID))
                .thenReturn(Optional.of(order));

        when(orderItemRepository.findAllByOrderIdOrderByIdAsc(ORDER_ID))
                .thenReturn(List.of());

        OrderDetailResponse response = orderService.getOrderById(
                CUSTOMER_ID,
                ORDER_ID
        );

        assertEquals(ORDER_ID, response.id());
        assertEquals(new BigDecimal("50.00"), response.totalAmount());
        assertEquals("Nguyen Van A", response.recipientName());
        assertEquals("0912345678", response.phone());
        assertEquals(OrderStatus.PENDING, response.orderStatus());
        assertTrue(response.items().isEmpty());

        verify(orderRepository).findById(ORDER_ID);
        verify(orderItemRepository)
                .findAllByOrderIdOrderByIdAsc(ORDER_ID);
    }

    @Test
    void shouldThrowResourceNotFoundExceptionWhenOrderDoesNotExist() {
        when(orderRepository.findById(ORDER_ID))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> orderService.getOrderById(CUSTOMER_ID, ORDER_ID)
        );

        verify(orderItemRepository, never())
                .findAllByOrderIdOrderByIdAsc(anyLong());
    }

    @Test
    void shouldThrowForbiddenExceptionWhenOrderBelongsToAnotherCustomer() {
        Long anotherCustomerId = 2L;

        Order order = mock(Order.class);
        User anotherCustomer = mock(User.class);

        when(order.getCustomer()).thenReturn(anotherCustomer);
        when(anotherCustomer.getId()).thenReturn(anotherCustomerId);

        when(orderRepository.findById(ORDER_ID))
                .thenReturn(Optional.of(order));

        assertThrows(
                ForbiddenException.class,
                () -> orderService.getOrderById(CUSTOMER_ID, ORDER_ID)
        );

        verify(orderRepository).findById(ORDER_ID);

        verify(orderItemRepository, never())
                .findAllByOrderIdOrderByIdAsc(anyLong());
    }

    @Test
    void shouldCancelPendingOrderSuccessfullyAndRestoreStock() {
        Order pendingOrder = createOrderMock(
                OrderStatus.PENDING,
                CUSTOMER_ID
        );

        Order cancelledOrder = createOrderMock(
                OrderStatus.CANCELLED,
                CUSTOMER_ID
        );

        Product firstProduct = createProduct(
                101L, ProductStatus.ACTIVE, 10,
                "25.00", "Product A", "SKU-A"
        );

        Product secondProduct = createProduct(
                102L, ProductStatus.ACTIVE, 10,
                "20.00", "Product B", "SKU-B"
        );

        OrderItem firstItem = createOrderItem(
                pendingOrder, firstProduct, 100L, 2
        );

        OrderItem secondItem = createOrderItem(
                pendingOrder, secondProduct, 101L, 3
        );

        when(orderRepository.findById(ORDER_ID))
                .thenReturn(
                        Optional.of(pendingOrder),
                        Optional.of(cancelledOrder)
                );

        when(orderRepository.cancelPendingOrder(
                ORDER_ID,
                CUSTOMER_ID,
                OrderStatus.PENDING,
                OrderStatus.CANCELLED
        )).thenReturn(1);

        when(orderItemRepository.findAllByOrderIdOrderByIdAsc(ORDER_ID))
                .thenReturn(List.of(secondItem, firstItem));

        when(productRepository.restoreStock(101L, 2)).thenReturn(1);
        when(productRepository.restoreStock(102L, 3)).thenReturn(1);

        OrderDetailResponse response = orderService.cancelOrder(
                CUSTOMER_ID,
                ORDER_ID
        );

        assertEquals(ORDER_ID, response.id());
        assertEquals(OrderStatus.CANCELLED, response.orderStatus());
        assertEquals(PaymentStatus.UNPAID, response.paymentStatus());
        assertEquals(2, response.items().size());

        assertEquals(102L, response.items().get(0).productId());
        assertEquals(3, response.items().get(0).quantity());

        assertEquals(101L, response.items().get(1).productId());
        assertEquals(2, response.items().get(1).quantity());

        verify(orderRepository).cancelPendingOrder(
                ORDER_ID,
                CUSTOMER_ID,
                OrderStatus.PENDING,
                OrderStatus.CANCELLED
        );

        InOrder inOrder = inOrder(productRepository);

        inOrder.verify(productRepository).restoreStock(101L, 2);
        inOrder.verify(productRepository).restoreStock(102L, 3);

        verifyNoMoreInteractions(productRepository);
    }

    @Test
    void shouldThrowResourceNotFoundExceptionWhenCancellingNonExistingOrder() {
        when(orderRepository.findById(ORDER_ID))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> orderService.cancelOrder(CUSTOMER_ID, ORDER_ID)
        );

        verify(orderRepository, never()).cancelPendingOrder(
                anyLong(),
                anyLong(),
                any(OrderStatus.class),
                any(OrderStatus.class)
        );

        verifyNoInteractions(orderItemRepository);
        verifyNoInteractions(productRepository);
    }

    @Test
    void shouldThrowForbiddenExceptionWhenCancellingAnotherCustomersOrder() {
        Order order = createOrderMock(
                OrderStatus.PENDING,
                2L
        );

        when(orderRepository.findById(ORDER_ID))
                .thenReturn(Optional.of(order));

        assertThrows(
                ForbiddenException.class,
                () -> orderService.cancelOrder(CUSTOMER_ID, ORDER_ID)
        );

        verify(orderRepository, never()).cancelPendingOrder(
                anyLong(),
                anyLong(),
                any(OrderStatus.class),
                any(OrderStatus.class)
        );

        verifyNoInteractions(orderItemRepository);
        verifyNoInteractions(productRepository);
    }

    @Test
    void shouldThrowConflictExceptionWhenCancellingNonPendingOrder() {
        Order order = createOrderMock(
                OrderStatus.CONFIRMED,
                CUSTOMER_ID
        );

        when(orderRepository.findById(ORDER_ID))
                .thenReturn(Optional.of(order));

        when(orderRepository.cancelPendingOrder(
                ORDER_ID,
                CUSTOMER_ID,
                OrderStatus.PENDING,
                OrderStatus.CANCELLED
        )).thenReturn(0);

        assertThrows(
                ConflictException.class,
                () -> orderService.cancelOrder(CUSTOMER_ID, ORDER_ID)
        );

        verifyNoInteractions(orderItemRepository);
        verifyNoInteractions(productRepository);

        verify(orderRepository, times(1)).findById(ORDER_ID);
    }

    @Test
    void shouldThrowResourceNotFoundExceptionWhenStockRestorationFails() {
        Order order = createOrderMock(
                OrderStatus.PENDING,
                CUSTOMER_ID
        );

        Product product = createProduct(
                101L, ProductStatus.ACTIVE, 10,
                "25.00", "Product A", "SKU-A"
        );

        OrderItem orderItem = createOrderItem(
                order, product, 100L, 2
        );

        when(orderRepository.findById(ORDER_ID))
                .thenReturn(Optional.of(order));

        when(orderRepository.cancelPendingOrder(
                ORDER_ID,
                CUSTOMER_ID,
                OrderStatus.PENDING,
                OrderStatus.CANCELLED
        )).thenReturn(1);

        when(orderItemRepository.findAllByOrderIdOrderByIdAsc(ORDER_ID))
                .thenReturn(List.of(orderItem));

        when(productRepository.restoreStock(101L, 2))
                .thenReturn(0);

        assertThrows(
                ResourceNotFoundException.class,
                () -> orderService.cancelOrder(CUSTOMER_ID, ORDER_ID)
        );

        verify(productRepository).restoreStock(101L, 2);

        verify(orderRepository, times(1)).findById(ORDER_ID);
    }

    @Test
    void shouldStopStockRestorationWhenLaterProductFails() {
        Order order = createOrderMock(
                OrderStatus.PENDING,
                CUSTOMER_ID
        );

        Product firstProduct = createProduct(
                101L, ProductStatus.ACTIVE, 10,
                "25.00", "Product A", "SKU-A"
        );

        Product secondProduct = createProduct(
                102L, ProductStatus.ACTIVE, 10,
                "20.00", "Product B", "SKU-B"
        );

        OrderItem firstItem = createOrderItem(
                order, firstProduct, 100L, 2
        );

        OrderItem secondItem = createOrderItem(
                order, secondProduct, 101L, 3
        );

        when(orderRepository.findById(ORDER_ID))
                .thenReturn(Optional.of(order));

        when(orderRepository.cancelPendingOrder(
                ORDER_ID,
                CUSTOMER_ID,
                OrderStatus.PENDING,
                OrderStatus.CANCELLED
        )).thenReturn(1);

        when(orderItemRepository.findAllByOrderIdOrderByIdAsc(ORDER_ID))
                .thenReturn(List.of(firstItem, secondItem));

        when(productRepository.restoreStock(101L, 2)).thenReturn(1);
        when(productRepository.restoreStock(102L, 3)).thenReturn(0);

        assertThrows(
                ResourceNotFoundException.class,
                () -> orderService.cancelOrder(CUSTOMER_ID, ORDER_ID)
        );

        InOrder inOrder = inOrder(productRepository);

        inOrder.verify(productRepository).restoreStock(101L, 2);
        inOrder.verify(productRepository).restoreStock(102L, 3);

        verifyNoMoreInteractions(productRepository);
        verify(orderRepository, times(1)).findById(ORDER_ID);
    }

    private void mockCartWithItems(List<CartItem> cartItems) {
        when(cartRepository.findByCustomerId(CUSTOMER_ID))
                .thenReturn(Optional.of(cart));

        when(cartItemRepository.findAllByCartIdOrderByIdAsc(CART_ID))
                .thenReturn(cartItems);
    }

    private void mockOrderPersistence() {
        when(productRepository.deductStock(
                anyLong(),
                anyInt(),
                eq(ProductStatus.ACTIVE)
        )).thenReturn(1);

        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation -> {
                    Order savedOrder = invocation.getArgument(0);
                    setId(savedOrder, ORDER_ID);
                    return savedOrder;
                });

        when(orderItemRepository.saveAll(any())).thenAnswer(invocation -> {
            Iterable<OrderItem> iterable = invocation.getArgument(0);

            List<OrderItem> orderItems = new ArrayList<>();
            iterable.forEach(orderItems::add);

            for (int i = 0; i < orderItems.size(); i++) {
                setId(orderItems.get(i), 100L + i);
            }

            return orderItems;
        });
    }

    private Cart createCart(Long id) {
        Cart result = new Cart(customer);
        setId(result, id);
        return result;
    }

    private Product createProduct(
            Long id,
            ProductStatus status,
            int stockQuantity,
            String price,
            String name,
            String sku
    ) {
        Product product = mock(Product.class);

        when(product.getId()).thenReturn(id);
        when(product.getStatus()).thenReturn(status);
        when(product.getStockQuantity()).thenReturn(stockQuantity);
        when(product.getPrice()).thenReturn(new BigDecimal(price));
        when(product.getName()).thenReturn(name);
        when(product.getSku()).thenReturn(sku);

        return product;
    }

    private void setId(Object entity, Long id) {
        try {
            Field idField = entity.getClass().getDeclaredField("id");
            idField.setAccessible(true);
            idField.set(entity, id);
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException(
                    "Unable to set entity ID for test",
                    exception
            );
        }
    }

    private Order createOrderMock(
            OrderStatus status,
            Long orderCustomerId
    ) {
        User orderCustomer = mock(User.class);
        Order order = mock(Order.class);

        LocalDateTime now = LocalDateTime.now();

        when(orderCustomer.getId()).thenReturn(orderCustomerId);

        when(order.getId()).thenReturn(ORDER_ID);
        when(order.getCustomer()).thenReturn(orderCustomer);
        when(order.getTotalAmount()).thenReturn(new BigDecimal("50.00"));
        when(order.getRecipientName()).thenReturn("Nguyen Van A");
        when(order.getPhone()).thenReturn("0912345678");
        when(order.getAddress()).thenReturn("12 Example Street");
        when(order.getProvinceCity()).thenReturn("Ha Noi");
        when(order.getDistrict()).thenReturn("Hoan Kiem");
        when(order.getWard()).thenReturn("Hang Trong");
        when(order.getOrderStatus()).thenReturn(status);
        when(order.getPaymentStatus()).thenReturn(PaymentStatus.UNPAID);
        when(order.getCreatedAt()).thenReturn(now);
        when(order.getUpdatedAt()).thenReturn(now);

        return order;
    }

    private OrderItem createOrderItem(
            Order order,
            Product product,
            Long itemId,
            Integer quantity
    ) {
        BigDecimal unitPrice = product.getPrice();

        OrderItem orderItem = new OrderItem(
                order,
                product,
                product.getName(),
                product.getSku(),
                unitPrice,
                quantity,
                unitPrice.multiply(BigDecimal.valueOf(quantity))
        );

        setId(orderItem, itemId);

        return orderItem;
    }

}

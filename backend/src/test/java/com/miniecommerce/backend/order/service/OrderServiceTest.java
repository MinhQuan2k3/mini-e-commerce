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
import com.miniecommerce.backend.user.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import java.lang.reflect.Field;
import java.math.BigDecimal;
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
}

package com.miniecommerce.backend.order.service;

import com.miniecommerce.backend.cart.entity.Cart;
import com.miniecommerce.backend.cart.entity.CartItem;
import com.miniecommerce.backend.cart.repository.CartItemRepository;
import com.miniecommerce.backend.cart.repository.CartRepository;
import com.miniecommerce.backend.category.entity.Category;
import com.miniecommerce.backend.category.entity.CategoryStatus;
import com.miniecommerce.backend.category.repository.CategoryRepository;
import com.miniecommerce.backend.order.repository.OrderItemRepository;
import com.miniecommerce.backend.order.repository.OrderRepository;
import com.miniecommerce.backend.order.dto.CheckoutRequest;
import com.miniecommerce.backend.common.exception.ConflictException;
import com.miniecommerce.backend.product.entity.Product;
import com.miniecommerce.backend.product.entity.ProductStatus;
import com.miniecommerce.backend.product.repository.ProductRepository;
import com.miniecommerce.backend.user.entity.User;
import com.miniecommerce.backend.user.entity.UserRole;
import com.miniecommerce.backend.user.repository.UserRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class OrderServiceIntegrationTest {

    @Autowired
    private OrderService orderService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;


    @Test
    void shouldRollbackAllInventoryDeductionsWhenLaterProductHasInsufficientStock() {
        // Arrange
        User customer = createCustomer();

        Category category = categoryRepository.saveAndFlush(
                new Category(
                        "Test Category " + UUID.randomUUID(),
                        "Integration test category",
                        CategoryStatus.ACTIVE
                )
        );

        Product productA = createProduct(
                category,
                "SKU-A-" + UUID.randomUUID(),
                10
        );

        Product productB = createProduct(
                category,
                "SKU-B-" + UUID.randomUUID(),
                1
        );

        Cart cart = cartRepository.saveAndFlush(new Cart(customer));

        // Product A: đủ hàng, trừ kho thành công trước.
        cartItemRepository.saveAndFlush(
                new CartItem(cart, productA, 2)
        );

        // Product B: không đủ hàng, trừ kho thất bại sau.
        cartItemRepository.saveAndFlush(
                new CartItem(cart, productB, 3)
        );

        long initialOrderCount = orderRepository.count();
        long initialOrderItemCount = orderItemRepository.count();

        // Act
        assertThrows(
                ConflictException.class,
                () -> orderService.checkout(customer.getId(), validCheckoutRequest())
        );

        // Assert: tồn kho phải được rollback.
        Product reloadedProductA = productRepository.findById(productA.getId())
                .orElseThrow();

        Product reloadedProductB = productRepository.findById(productB.getId())
                .orElseThrow();

        assertEquals(10, reloadedProductA.getStockQuantity());
        assertEquals(1, reloadedProductB.getStockQuantity());

        // Không phát sinh Order hoặc OrderItem.
        assertEquals(initialOrderCount, orderRepository.count());
        assertEquals(initialOrderItemCount, orderItemRepository.count());

        // CartItem vẫn phải được giữ lại.
        assertEquals(
                2,
                cartItemRepository.findAllByCartIdOrderByIdAsc(cart.getId()).size()
        );
    }


    @Test
    void shouldCheckoutSuccessfullyAndUpdateInventoryAndCart() {
        // Arrange
        User customer = createCustomer();

        Category category = categoryRepository.saveAndFlush(
                new Category(
                        "Success Category " + UUID.randomUUID(),
                        "Successful checkout test",
                        CategoryStatus.ACTIVE
                )
        );

        Product productA = createProduct(
                category,
                "SUCCESS-A-" + UUID.randomUUID(),
                10
        );

        Product productB = createProduct(
                category,
                "SUCCESS-B-" + UUID.randomUUID(),
                8
        );

        Cart cart = cartRepository.saveAndFlush(new Cart(customer));

        cartItemRepository.saveAndFlush(
                new CartItem(cart, productA, 2)
        );

        cartItemRepository.saveAndFlush(
                new CartItem(cart, productB, 3)
        );

        long initialOrderCount = orderRepository.count();
        long initialOrderItemCount = orderItemRepository.count();

        // Act
        var response = orderService.checkout(
                customer.getId(),
                validCheckoutRequest()
        );

        // Assert: Order
        assertNotNull(response);
        assertEquals(
                0,
                new java.math.BigDecimal("500.00")
                        .compareTo(response.totalAmount())
        );
        assertEquals("PENDING", response.orderStatus().name());
        assertEquals("UNPAID", response.paymentStatus().name());
        assertNull(response.paidAt());

        // Assert: OrderItems
        assertEquals(2, response.items().size());

        var itemA = response.items().stream()
                .filter(item -> item.productId().equals(productA.getId()))
                .findFirst()
                .orElseThrow();

        assertEquals(productA.getName(), itemA.productNameSnapshot());
        assertEquals(productA.getSku(), itemA.skuSnapshot());
        assertEquals(new java.math.BigDecimal("100.00"),
                itemA.unitPrice());
        assertEquals(new java.math.BigDecimal("200.00"),
                itemA.itemTotal());

        var itemB = response.items().stream()
                .filter(item -> item.productId().equals(productB.getId()))
                .findFirst()
                .orElseThrow();

        assertEquals(productB.getName(), itemB.productNameSnapshot());
        assertEquals(productB.getSku(), itemB.skuSnapshot());
        assertEquals(new java.math.BigDecimal("100.00"),
                itemB.unitPrice());
        assertEquals(new java.math.BigDecimal("300.00"),
                itemB.itemTotal());

        assertEquals(
                2,
                response.items().stream()
                        .filter(item -> item.productId().equals(productA.getId()))
                        .findFirst()
                        .orElseThrow()
                        .quantity()
        );

        assertEquals(
                3,
                response.items().stream()
                        .filter(item -> item.productId().equals(productB.getId()))
                        .findFirst()
                        .orElseThrow()
                        .quantity()
        );

        // Assert: Inventory
        assertEquals(
                8,
                productRepository.findById(productA.getId())
                        .orElseThrow()
                        .getStockQuantity()
        );

        assertEquals(
                5,
                productRepository.findById(productB.getId())
                        .orElseThrow()
                        .getStockQuantity()
        );

        // Assert: Order and OrderItems persisted
        assertEquals(initialOrderCount + 1, orderRepository.count());
        assertEquals(initialOrderItemCount + 2, orderItemRepository.count());

        // Assert: CartItems deleted
        assertTrue(
                cartItemRepository.findAllByCartIdOrderByIdAsc(cart.getId()).isEmpty()
        );
    }



    private User createCustomer() {
        User customer = new User(
                "checkout-test-" + UUID.randomUUID() + "@example.com",
                "test-password-hash",
                UserRole.CUSTOMER
        );

        return userRepository.saveAndFlush(customer);
    }

    private Product createProduct(
            Category category,
            String sku,
            int stockQuantity
    ) {
        Product product = new Product(
                sku,
                "Test Product " + sku,
                "Integration test product",
                new java.math.BigDecimal("100.00"),
                stockQuantity,
                null,
                category,
                ProductStatus.ACTIVE
        );

        return productRepository.saveAndFlush(product);
    }

    private CheckoutRequest validCheckoutRequest() {
        return new CheckoutRequest(
                "Nguyen Van A",
                "0912345678",
                "123 Test Street",
                "Ha Noi",
                "Cau Giay",
                "Dich Vong"
        );
    }

}

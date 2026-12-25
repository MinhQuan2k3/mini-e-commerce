package com.miniecommerce.backend.order.controller;

import com.miniecommerce.backend.auth.service.JwtService;
import com.miniecommerce.backend.cart.entity.Cart;
import com.miniecommerce.backend.cart.entity.CartItem;
import com.miniecommerce.backend.cart.repository.CartItemRepository;
import com.miniecommerce.backend.cart.repository.CartRepository;
import com.miniecommerce.backend.category.entity.Category;
import com.miniecommerce.backend.category.entity.CategoryStatus;
import com.miniecommerce.backend.category.repository.CategoryRepository;
import com.miniecommerce.backend.order.repository.OrderItemRepository;
import com.miniecommerce.backend.order.repository.OrderRepository;
import com.miniecommerce.backend.product.entity.Product;
import com.miniecommerce.backend.product.entity.ProductStatus;
import com.miniecommerce.backend.product.repository.ProductRepository;
import com.miniecommerce.backend.user.entity.User;
import com.miniecommerce.backend.user.entity.UserRole;
import com.miniecommerce.backend.user.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CheckoutRollbackIntegrationTest {

    private static final String CHECKOUT_URL = "/api/orders/checkout";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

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

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private Long customerId;
    private Long categoryId;
    private Long firstProductId;
    private Long secondProductId;
    private Long cartId;

    @Test
    void shouldRollbackEntireCheckoutWhenLaterProductHasInsufficientStock()
            throws Exception {
        // Arrange
        User customer = userRepository.saveAndFlush(
                new User(
                        uniqueEmail(),
                        "test-password-hash",
                        UserRole.CUSTOMER
                )
        );
        customerId = customer.getId();

        Category category = categoryRepository.saveAndFlush(
                new Category(
                        "Rollback Test Category " + UUID.randomUUID(),
                        "Checkout rollback integration test",
                        CategoryStatus.ACTIVE
                )
        );
        categoryId = category.getId();

        Product firstProduct = createProduct(
                category,
                "ROLLBACK-A-",
                "Product A",
                10
        );

        Product secondProduct = createProduct(
                category,
                "ROLLBACK-B-",
                "Product B",
                1
        );

        firstProductId = firstProduct.getId();
        secondProductId = secondProduct.getId();

        Cart cart = cartRepository.saveAndFlush(new Cart(customer));
        cartId = cart.getId();

        cartItemRepository.saveAndFlush(
                new CartItem(cart, firstProduct, 2)
        );

        cartItemRepository.saveAndFlush(
                new CartItem(cart, secondProduct, 3)
        );

        long orderCountBefore = orderRepository.count();
        long orderItemCountBefore = orderItemRepository.count();

        // Act & Assert: Checkout must fail because Product B has insufficient stock.
        mockMvc.perform(
                        post(CHECKOUT_URL)
                                .contextPath("/api")
                                .header(
                                        HttpHeaders.AUTHORIZATION,
                                        bearerToken(customer)
                                )
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(validCheckoutJson())
                )
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.success").value(false));

        // Assert: Both products must retain their original stock quantities.
        Product persistedFirstProduct = productRepository
                .findById(firstProductId)
                .orElseThrow();

        Product persistedSecondProduct = productRepository
                .findById(secondProductId)
                .orElseThrow();

        assertThat(persistedFirstProduct.getStockQuantity()).isEqualTo(10);
        assertThat(persistedSecondProduct.getStockQuantity()).isEqualTo(1);

        // Assert: Cart items must remain unchanged.
        var persistedCartItems = cartItemRepository
                .findAllByCartIdOrderByIdAsc(cartId);

        assertThat(persistedCartItems)
                .hasSize(2)
                .extracting(CartItem::getQuantity)
                .containsExactly(2, 3);

        assertThat(persistedCartItems)
                .extracting(item -> item.getProduct().getId())
                .containsExactly(firstProductId, secondProductId);

        // Assert: No Order or OrderItem must be persisted.
        assertThat(orderRepository.count()).isEqualTo(orderCountBefore);
        assertThat(orderItemRepository.count()).isEqualTo(orderItemCountBefore);
    }

    private Product createProduct(
            Category category,
            String skuPrefix,
            String name,
            int stockQuantity
    ) {
        String sku = skuPrefix + UUID.randomUUID();

        return productRepository.saveAndFlush(
                new Product(
                        sku,
                        name + " " + sku,
                        "Checkout rollback integration test product",
                        new BigDecimal("100.00"),
                        stockQuantity,
                        null,
                        category,
                        ProductStatus.ACTIVE
                )
        );
    }

    private String uniqueEmail() {
        return "checkout-rollback-" + UUID.randomUUID() + "@example.com";
    }

    private String bearerToken(User user) {
        return "Bearer " + jwtService.generateToken(user);
    }

    private String validCheckoutJson() {
        return """
                {
                    "recipientName": "Nguyen Van A",
                    "phone": "0912345678",
                    "address": "123 Test Street",
                    "provinceCity": "Ha Noi",
                    "district": "Cau Giay",
                    "ward": "Dich Vong"
                }
                """;
    }

    @AfterEach
    void cleanUp() {
        // 1. Delete CartItems before deleting Cart.
        if (cartId != null) {
            jdbcTemplate.update(
                    "DELETE FROM cart_items WHERE cart_id = ?",
                    cartId
            );
        }

        // 2. Delete OrderItems before deleting Orders.
        if (customerId != null) {
            jdbcTemplate.update(
                    """
                    DELETE FROM order_items
                    WHERE order_id IN (
                        SELECT id FROM orders WHERE customer_id = ?
                    )
                    """,
                    customerId
            );

            // 3. Delete Orders.
            jdbcTemplate.update(
                    "DELETE FROM orders WHERE customer_id = ?",
                    customerId
            );

            // 4. Delete Cart.
            jdbcTemplate.update(
                    "DELETE FROM carts WHERE customer_id = ?",
                    customerId
            );
        }

        // 5. Delete Products after CartItems and OrderItems are gone.
        if (firstProductId != null) {
            productRepository.deleteById(firstProductId);
        }

        if (secondProductId != null) {
            productRepository.deleteById(secondProductId);
        }

        // 6. Delete Category after Products are gone.
        if (categoryId != null) {
            categoryRepository.deleteById(categoryId);
        }

        // 7. Delete Customer last.
        if (customerId != null) {
            userRepository.deleteById(customerId);
        }
    }
}

package com.miniecommerce.backend.order.controller;

import com.miniecommerce.backend.auth.service.JwtService;
import com.miniecommerce.backend.category.entity.Category;
import com.miniecommerce.backend.category.entity.CategoryStatus;
import com.miniecommerce.backend.category.repository.CategoryRepository;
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
import com.miniecommerce.backend.user.entity.UserRole;
import com.miniecommerce.backend.user.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CancelOrderRollbackIntegrationTest {

    private static final String CANCEL_ORDER_URL = "/orders/{id}/cancel";
    private static final String STOCK_CONSTRAINT =
            "chk_cancel_order_rollback_stock";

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
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private Long customerId;
    private Long categoryId;
    private Long firstProductId;
    private Long secondProductId;
    private Long orderId;

    @Test
    void shouldRollbackCancellationWhenLaterStockRestorationFails()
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
                        "Cancel Rollback Category " + UUID.randomUUID(),
                        "Cancel rollback integration test",
                        CategoryStatus.ACTIVE
                )
        );
        categoryId = category.getId();

        Product firstProduct = createProduct(category, "CANCEL-A-");
        Product secondProduct = createProduct(category, "CANCEL-B-");

        firstProductId = firstProduct.getId();
        secondProductId = secondProduct.getId();

        Order order = orderRepository.saveAndFlush(
                new Order(
                        customer,
                        new BigDecimal("500.00"),
                        "Test Recipient",
                        "0912345678",
                        "Test Address",
                        "Ha Noi",
                        "Cau Giay",
                        "Dich Vong",
                        OrderStatus.PENDING,
                        PaymentStatus.UNPAID
                )
        );
        orderId = order.getId();

        orderItemRepository.saveAndFlush(
                createOrderItem(order, firstProduct, 2)
        );

        orderItemRepository.saveAndFlush(
                createOrderItem(order, secondProduct, 3)
        );

        /*
         * Force the second product's stock restoration to fail.
         * The first product can still be updated successfully.
         */
        jdbcTemplate.execute(
                """
                ALTER TABLE products
                ADD CONSTRAINT chk_cancel_order_rollback_stock
                CHECK (
                    id <> %d OR stock_quantity <= 10
                )
                """.formatted(secondProductId)
        );

        // Act & Assert
        mockMvc.perform(
                        patch(CANCEL_ORDER_URL, orderId)
                                .header(
                                        HttpHeaders.AUTHORIZATION,
                                        bearerToken(customer)
                                )
                )
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.success").value(false));

        // Assert: The first stock restoration must also be rolled back.
        assertThat(stockOf(firstProductId)).isEqualTo(10);

        // Assert: The second product retains its original stock.
        assertThat(stockOf(secondProductId)).isEqualTo(10);

        // Assert: Order status must remain PENDING.
        assertThat(orderStatus(orderId)).isEqualTo("PENDING");

        // Assert: Both OrderItems must remain unchanged.
        assertThat(orderItemRepository.findAllByOrderIdOrderByIdAsc(orderId))
                .hasSize(2)
                .extracting(OrderItem::getQuantity)
                .containsExactly(2, 3);
    }

    private Product createProduct(Category category, String skuPrefix) {
        String sku = skuPrefix + UUID.randomUUID();

        return productRepository.saveAndFlush(
                new Product(
                        sku,
                        "Rollback Product " + sku,
                        "Cancel rollback integration test product",
                        new BigDecimal("100.00"),
                        10,
                        null,
                        category,
                        ProductStatus.ACTIVE
                )
        );
    }

    private OrderItem createOrderItem(
            Order order,
            Product product,
            int quantity
    ) {
        BigDecimal unitPrice = new BigDecimal("100.00");

        return new OrderItem(
                order,
                product,
                product.getName(),
                product.getSku(),
                unitPrice,
                quantity,
                unitPrice.multiply(BigDecimal.valueOf(quantity))
        );
    }

    private Integer stockOf(Long productId) {
        return jdbcTemplate.queryForObject(
                "SELECT stock_quantity FROM products WHERE id = ?",
                Integer.class,
                productId
        );
    }

    private String orderStatus(Long id) {
        return jdbcTemplate.queryForObject(
                "SELECT order_status FROM orders WHERE id = ?",
                String.class,
                id
        );
    }

    private String uniqueEmail() {
        return "cancel-rollback-" + UUID.randomUUID() + "@example.com";
    }

    private String bearerToken(User user) {
        return "Bearer " + jwtService.generateToken(user);
    }

    @AfterEach
    void cleanUp() {
        // Remove the test-only constraint first.
        jdbcTemplate.execute(
                "ALTER TABLE products DROP CONSTRAINT IF EXISTS "
                        + STOCK_CONSTRAINT
        );

        if (orderId != null) {
            jdbcTemplate.update(
                    "DELETE FROM order_items WHERE order_id = ?",
                    orderId
            );

            jdbcTemplate.update(
                    "DELETE FROM orders WHERE id = ?",
                    orderId
            );
        }

        if (firstProductId != null) {
            productRepository.deleteById(firstProductId);
        }

        if (secondProductId != null) {
            productRepository.deleteById(secondProductId);
        }

        if (categoryId != null) {
            categoryRepository.deleteById(categoryId);
        }

        if (customerId != null) {
            userRepository.deleteById(customerId);
        }
    }
}

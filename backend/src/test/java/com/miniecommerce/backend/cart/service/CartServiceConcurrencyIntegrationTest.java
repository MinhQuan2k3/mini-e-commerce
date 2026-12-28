package com.miniecommerce.backend.cart.service;

import com.miniecommerce.backend.cart.dto.CartResponse;
import com.miniecommerce.backend.user.entity.User;
import com.miniecommerce.backend.user.entity.UserRole;
import com.miniecommerce.backend.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
class CartServiceConcurrencyIntegrationTest {

    @Autowired
    private CartService cartService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void shouldCreateOnlyOneCartWhenCustomerRequestsCartConcurrently()
            throws Exception {
        User customer = userRepository.saveAndFlush(
                new User(
                        "cart-concurrency-" + UUID.randomUUID() + "@example.com",
                        "test-password-hash",
                        UserRole.CUSTOMER
                )
        );

        Long customerId = customer.getId();

        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);

        ExecutorService executor = Executors.newFixedThreadPool(2);

        try {
            Future<CartResponse> firstRequest = executor.submit(() -> {
                ready.countDown();
                start.await();

                return cartService.getCart(customerId);
            });

            Future<CartResponse> secondRequest = executor.submit(() -> {
                ready.countDown();
                start.await();

                return cartService.getCart(customerId);
            });

            assertTrue(
                    ready.await(5, TimeUnit.SECONDS),
                    "Both requests should be ready before starting"
            );

            start.countDown();

            CartResponse firstResponse =
                    firstRequest.get(10, TimeUnit.SECONDS);

            CartResponse secondResponse =
                    secondRequest.get(10, TimeUnit.SECONDS);

            assertNotNull(firstResponse.id());
            assertEquals(
                    firstResponse.id(),
                    secondResponse.id(),
                    "Both requests should receive the same Cart"
            );

            Long cartCount = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM carts WHERE customer_id = ?",
                    Long.class,
                    customerId
            );

            assertEquals(
                    1L,
                    cartCount,
                    "Only one Cart should exist for the Customer"
            );
        } finally {
            executor.shutdownNow();
        }
    }
}

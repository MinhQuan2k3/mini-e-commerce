package com.miniecommerce.backend.order.controller;

import com.miniecommerce.backend.auth.service.JwtService;
import com.miniecommerce.backend.cart.entity.Cart;
import com.miniecommerce.backend.cart.entity.CartItem;
import com.miniecommerce.backend.cart.repository.CartItemRepository;
import com.miniecommerce.backend.cart.repository.CartRepository;
import com.miniecommerce.backend.category.entity.Category;
import com.miniecommerce.backend.category.entity.CategoryStatus;
import com.miniecommerce.backend.category.repository.CategoryRepository;
import com.miniecommerce.backend.product.entity.Product;
import com.miniecommerce.backend.product.entity.ProductStatus;
import com.miniecommerce.backend.product.repository.ProductRepository;
import com.miniecommerce.backend.user.entity.User;
import com.miniecommerce.backend.user.entity.UserRole;
import com.miniecommerce.backend.user.repository.UserRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class OrderControllerIntegrationTest {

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

    @Test
    void shouldCheckoutSuccessfullyAndReturnCreated() throws Exception {
        // Arrange
        User customer = createUser(UserRole.CUSTOMER);
        Product product = createProduct();

        Cart cart = cartRepository.saveAndFlush(new Cart(customer));
        cartItemRepository.saveAndFlush(
                new CartItem(cart, product, 2)
        );

        // Act & Assert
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
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message")
                        .value("Order created successfully"))
                .andExpect(jsonPath("$.data.totalAmount").value(200.0))
                .andExpect(jsonPath("$.data.recipientName")
                        .value("Nguyen Van A"))
                .andExpect(jsonPath("$.data.phone")
                        .value("0912345678"))
                .andExpect(jsonPath("$.data.orderStatus")
                        .value("PENDING"))
                .andExpect(jsonPath("$.data.paymentStatus")
                        .value("UNPAID"))
                .andExpect(jsonPath("$.data.paidAt").doesNotExist())
                .andExpect(jsonPath("$.data.items.length()").value(1))
                .andExpect(jsonPath("$.data.items[0].productId")
                        .value(product.getId().intValue()))
                .andExpect(jsonPath("$.data.items[0].quantity").value(2))
                .andExpect(jsonPath("$.data.items[0].productNameSnapshot")
                        .value(product.getName()))
                .andExpect(jsonPath("$.data.items[0].skuSnapshot")
                        .value(product.getSku()))
                .andExpect(jsonPath("$.data.items[0].unitPrice")
                        .value(100.0))
                .andExpect(jsonPath("$.data.items[0].itemTotal")
                        .value(200.0));
    }

    @Test
    void shouldReturnBadRequestWhenPhoneNumberIsInvalid() throws Exception {
        // Arrange
        User customer = createUser(UserRole.CUSTOMER);

        String invalidPhoneJson = """
                {
                    "recipientName": "Nguyen Van A",
                    "phone": "12345",
                    "address": "123 Test Street",
                    "provinceCity": "Ha Noi",
                    "district": "Cau Giay",
                    "ward": "Dich Vong"
                }
                """;

        // Act & Assert
        mockMvc.perform(
                        post(CHECKOUT_URL)
                                .contextPath("/api")
                                .header(
                                        HttpHeaders.AUTHORIZATION,
                                        bearerToken(customer)
                                )
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(invalidPhoneJson)
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void shouldReturnConflictWhenCartIsEmpty() throws Exception {
        // Arrange
        User customer = createUser(UserRole.CUSTOMER);

        // Act & Assert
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
    }

    @Test
    void shouldReturnForbiddenWhenAdminAttemptsCheckout() throws Exception {
        // Arrange
        User admin = createUser(UserRole.ADMIN);

        // Act & Assert
        mockMvc.perform(
                        post(CHECKOUT_URL)
                                .contextPath("/api")
                                .header(
                                        HttpHeaders.AUTHORIZATION,
                                        bearerToken(admin)
                                )
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(validCheckoutJson())
                )
                .andExpect(status().isForbidden());
    }

    private User createUser(UserRole role) {
        String email = "checkout-controller-test-"
                + UUID.randomUUID()
                + "@example.com";

        return userRepository.saveAndFlush(
                new User(email, "test-password-hash", role)
        );
    }

    private Product createProduct() {
        Category category = categoryRepository.saveAndFlush(
                new Category(
                        "Checkout Test Category " + UUID.randomUUID(),
                        "Checkout controller integration test",
                        CategoryStatus.ACTIVE
                )
        );

        String sku = "CHECKOUT-" + UUID.randomUUID();

        Product product = new Product(
                sku,
                "Test Product " + sku,
                "Checkout controller integration test product",
                new BigDecimal("100.00"),
                10,
                null,
                category,
                ProductStatus.ACTIVE
        );

        return productRepository.saveAndFlush(product);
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
}

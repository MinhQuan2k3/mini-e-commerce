package com.miniecommerce.backend.cart.controller;

import com.miniecommerce.backend.auth.service.JwtService;
import com.miniecommerce.backend.cart.entity.Cart;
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
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class CartControllerIntegrationTest {

    private static final String CART_URL = "/api/cart";
    private static final String ADD_ITEM_URL = "/api/cart/items";

    @Autowired
    private MockMvc mockMvc;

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
    private JwtService jwtService;

    @Test
    void shouldReturnEmptyCartAndCreateCartWhenCustomerGetsCart()
            throws Exception {
        User customer = createUser(UserRole.CUSTOMER);
        String token = jwtService.generateToken(customer);

        mockMvc.perform(get(CART_URL)
                        .contextPath("/api")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(token)))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message")
                        .value("Cart retrieved successfully"))
                .andExpect(jsonPath("$.data.id").isNumber())
                .andExpect(jsonPath("$.data.items").isArray())
                .andExpect(jsonPath("$.data.items").isEmpty())
                .andExpect(jsonPath("$.data.totalAmount").value(0))
                .andExpect(jsonPath("$.data.checkoutAllowed").value(false))
                .andExpect(jsonPath("$.data.updatedAt").exists());

        assertEquals(
                1,
                cartRepository.findByCustomerId(customer.getId()).stream()
                        .count()
        );
    }

    @Test
    void shouldAddProductToCartSuccessfully() throws Exception {
        User customer = createUser(UserRole.CUSTOMER);
        Product product = createProduct(10, ProductStatus.ACTIVE);
        String token = jwtService.generateToken(customer);

        mockMvc.perform(post(ADD_ITEM_URL)
                        .contextPath("/api")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "productId": %d,
                                    "quantity": 2
                                }
                                """.formatted(product.getId())))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message")
                        .value("Product added to cart successfully"))
                .andExpect(jsonPath("$.data.productId")
                        .value(product.getId()))
                .andExpect(jsonPath("$.data.quantity").value(2))
                .andExpect(jsonPath("$.data.subtotal").value(200));
    }

    @Test
    void shouldAccumulateQuantityWhenAddingExistingProduct()
            throws Exception {
        User customer = createUser(UserRole.CUSTOMER);
        Product product = createProduct(10, ProductStatus.ACTIVE);
        String token = jwtService.generateToken(customer);

        addProduct(token, product.getId(), 2)
                .andExpect(status().isOk());

        mockMvc.perform(post(ADD_ITEM_URL)
                        .contextPath("/api")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "productId": %d,
                                    "quantity": 3
                                }
                                """.formatted(product.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.quantity").value(5))
                .andExpect(jsonPath("$.data.subtotal").value(500));

        Cart cart = cartRepository.findByCustomerId(customer.getId())
                .orElseThrow();

        assertEquals(
                1,
                cartItemRepository.findAllByCartIdOrderByIdAsc(cart.getId()).size()
        );
        assertEquals(
                5,
                cartItemRepository.findAllByCartIdOrderByIdAsc(cart.getId())
                        .get(0)
                        .getQuantity()
        );
    }

    @Test
    void shouldReturn409AndKeepExistingQuantityWhenAccumulatedQuantityExceedsStock()
            throws Exception {
        User customer = createUser(UserRole.CUSTOMER);
        Product product = createProduct(5, ProductStatus.ACTIVE);
        String token = jwtService.generateToken(customer);

        addProduct(token, product.getId(), 4)
                .andExpect(status().isOk());

        mockMvc.perform(post(ADD_ITEM_URL)
                        .contextPath("/api")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "productId": %d,
                                    "quantity": 2
                                }
                                """.formatted(product.getId())))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.success").value(false));

        Cart cart = cartRepository.findByCustomerId(customer.getId())
                .orElseThrow();

        assertEquals(
                4,
                cartItemRepository.findAllByCartIdOrderByIdAsc(cart.getId())
                        .get(0)
                        .getQuantity()
        );
    }

    @Test
    void shouldReturn409WhenAddingInactiveProduct() throws Exception {
        User customer = createUser(UserRole.CUSTOMER);
        Product product = createProduct(10, ProductStatus.INACTIVE);
        String token = jwtService.generateToken(customer);

        addProduct(token, product.getId(), 1)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void shouldReturn400WhenAddingProductWithInvalidQuantity()
            throws Exception {
        User customer = createUser(UserRole.CUSTOMER);
        Product product = createProduct(10, ProductStatus.ACTIVE);
        String token = jwtService.generateToken(customer);

        mockMvc.perform(post(ADD_ITEM_URL)
                        .contextPath("/api")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "productId": %d,
                                    "quantity": 0
                                }
                                """.formatted(product.getId())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors[0].field").value("quantity"));
    }

    @Test
    void shouldUpdateCartItemQuantitySuccessfully() throws Exception {
        User customer = createUser(UserRole.CUSTOMER);
        Product product = createProduct(10, ProductStatus.ACTIVE);
        String token = jwtService.generateToken(customer);

        addProduct(token, product.getId(), 2)
                .andExpect(status().isOk());

        mockMvc.perform(put(CART_URL + "/items/" + product.getId())
                        .contextPath("/api")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "quantity": 4
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message")
                        .value("Cart item updated successfully"))
                .andExpect(jsonPath("$.data.productId")
                        .value(product.getId()))
                .andExpect(jsonPath("$.data.quantity").value(4))
                .andExpect(jsonPath("$.data.subtotal").value(400));
    }

    @Test
    void shouldDeleteCartItemAndReturn204() throws Exception {
        User customer = createUser(UserRole.CUSTOMER);
        Product product = createProduct(10, ProductStatus.ACTIVE);
        String token = jwtService.generateToken(customer);

        addProduct(token, product.getId(), 2)
                .andExpect(status().isOk());

        mockMvc.perform(delete(CART_URL + "/items/" + product.getId())
                        .contextPath("/api")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(token)))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        Cart cart = cartRepository.findByCustomerId(customer.getId())
                .orElseThrow();

        assertEquals(
                0,
                cartItemRepository.findAllByCartIdOrderByIdAsc(cart.getId()).size()
        );
    }

    @Test
    void shouldReturn404WhenAddingNonExistentProduct() throws Exception {
        User customer = createUser(UserRole.CUSTOMER);
        String token = jwtService.generateToken(customer);

        mockMvc.perform(post(ADD_ITEM_URL)
                        .contextPath("/api")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "productId": 999999,
                                    "quantity": 1
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void shouldReturn409WhenUpdatingCartItemWithInactiveProduct()
            throws Exception {
        User customer = createUser(UserRole.CUSTOMER);
        Product product = createProduct(10, ProductStatus.ACTIVE);
        String token = jwtService.generateToken(customer);

        addProduct(token, product.getId(), 2)
                .andExpect(status().isOk());

        product.setStatus(ProductStatus.INACTIVE);
        productRepository.saveAndFlush(product);

        mockMvc.perform(put(CART_URL + "/items/" + product.getId())
                        .contextPath("/api")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "quantity": 4
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void shouldReturn404WhenUpdatingNonExistentCartItem() throws Exception {
        User customer = createUser(UserRole.CUSTOMER);
        String token = jwtService.generateToken(customer);

        mockMvc.perform(get(CART_URL)
                        .contextPath("/api")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(token)))
                .andExpect(status().isOk());

        mockMvc.perform(put(CART_URL + "/items/999999")
                        .contextPath("/api")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "quantity": 2
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void shouldReturn404WhenDeletingCartWithoutExistingCart()
            throws Exception {
        User customer = createUser(UserRole.CUSTOMER);
        String token = jwtService.generateToken(customer);

        mockMvc.perform(delete(CART_URL + "/items/999999")
                        .contextPath("/api")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(token)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void shouldNotAllowCustomerToAccessAnotherCustomersCart()
            throws Exception {
        User firstCustomer = createUser(UserRole.CUSTOMER);
        User secondCustomer = createUser(UserRole.CUSTOMER);
        Product product = createProduct(10, ProductStatus.ACTIVE);

        String firstToken = jwtService.generateToken(firstCustomer);
        String secondToken = jwtService.generateToken(secondCustomer);

        addProduct(firstToken, product.getId(), 2)
                .andExpect(status().isOk());

        mockMvc.perform(put(CART_URL + "/items/" + product.getId())
                        .contextPath("/api")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(secondToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "quantity": 5
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void shouldRejectGuestAndAdminFromAccessingCart()
            throws Exception {
        mockMvc.perform(get(CART_URL)
                        .contextPath("/api"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false));

        User admin = createUser(UserRole.ADMIN);
        String adminToken = jwtService.generateToken(admin);

        mockMvc.perform(get(CART_URL)
                        .contextPath("/api")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(adminToken)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.success").value(false));
    }

    private org.springframework.test.web.servlet.ResultActions addProduct(
            String token,
            Long productId,
            int quantity
    ) throws Exception {
        return mockMvc.perform(post(ADD_ITEM_URL)
                .contextPath("/api")
                .header(HttpHeaders.AUTHORIZATION, bearerToken(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "productId": %d,
                            "quantity": %d
                        }
                        """.formatted(productId, quantity)));
    }

    private User createUser(UserRole role) {
        String email = "cart-test-" + UUID.randomUUID() + "@example.com";

        return userRepository.saveAndFlush(
                new User(email, "test-password-hash", role)
        );
    }

    private Product createProduct(
            int stockQuantity,
            ProductStatus status
    ) {
        String uniqueId = UUID.randomUUID().toString();

        Category category = categoryRepository.saveAndFlush(
                new Category(
                        "Cart Category " + uniqueId,
                        "Category for Cart integration tests",
                        CategoryStatus.ACTIVE
                )
        );

        return productRepository.saveAndFlush(
                new Product(
                        "CART-" + uniqueId,
                        "Cart Test Product",
                        "Product for Cart integration tests",
                        new BigDecimal("100.00"),
                        stockQuantity,
                        null,
                        category,
                        status
                )
        );
    }

    private String bearerToken(String token) {
        return "Bearer " + token;
    }
}

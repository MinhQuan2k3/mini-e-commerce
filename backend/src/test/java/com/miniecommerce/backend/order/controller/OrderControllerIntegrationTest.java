package com.miniecommerce.backend.order.controller;

import com.miniecommerce.backend.auth.service.JwtService;
import com.miniecommerce.backend.cart.entity.Cart;
import com.miniecommerce.backend.cart.entity.CartItem;
import com.miniecommerce.backend.cart.repository.CartItemRepository;
import com.miniecommerce.backend.cart.repository.CartRepository;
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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class OrderControllerIntegrationTest {

    private static final String CHECKOUT_URL = "/api/orders/checkout";
    private static final String CANCEL_ORDER_URL = "/orders/{id}/cancel";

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

    @Test
    void shouldCancelPendingOrderAndRestoreStockSuccessfully() throws Exception {
        User customer = userRepository.save(createUser(UserRole.CUSTOMER));
        Product product = createProduct();

        Order order = createOrder(customer, OrderStatus.PENDING);
        createOrderItem(order, product);

        mockMvc.perform(patch(CANCEL_ORDER_URL, order.getId())
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(customer)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message")
                        .value("Order cancelled successfully"))
                .andExpect(jsonPath("$.data.id").value(order.getId()))
                .andExpect(jsonPath("$.data.orderStatus").value("CANCELLED"))
                .andExpect(jsonPath("$.data.paymentStatus").value("UNPAID"))
                .andExpect(jsonPath("$.data.items.length()").value(1));

        mockMvc.perform(patch(CANCEL_ORDER_URL, order.getId())
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(customer)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.success").value(false));

        Product restoredProduct = productRepository.findById(product.getId())
                .orElseThrow();

        org.assertj.core.api.Assertions.assertThat(
                restoredProduct.getStockQuantity()
        ).isEqualTo(12);
    }

    @Test
    void shouldReturnConflictWhenCancellingNonPendingOrder() throws Exception {
        User customer = userRepository.save(createUser(UserRole.CUSTOMER));
        Product product = createProduct();

        Order order = createOrder(customer, OrderStatus.CONFIRMED);
        createOrderItem(order, product);

        mockMvc.perform(patch(CANCEL_ORDER_URL, order.getId())
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(customer)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.success").value(false));

        Product unchangedProduct = productRepository.findById(product.getId())
                .orElseThrow();

        org.assertj.core.api.Assertions.assertThat(
                unchangedProduct.getStockQuantity()
        ).isEqualTo(10);
    }

    @Test
    void shouldReturnForbiddenWhenCancellingAnotherCustomersOrder()
            throws Exception {
        User customer = userRepository.save(createUser(UserRole.CUSTOMER));
        User anotherCustomer = userRepository.save(createUser(UserRole.CUSTOMER));

        Order order = createOrder(anotherCustomer, OrderStatus.PENDING);

        mockMvc.perform(patch(CANCEL_ORDER_URL, order.getId())
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(customer)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void shouldReturnNotFoundWhenCancellingNonExistingOrder() throws Exception {
        User customer = userRepository.save(createUser(UserRole.CUSTOMER));

        mockMvc.perform(patch(CANCEL_ORDER_URL, 999999L)
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(customer)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void shouldReturnForbiddenWhenAdminAttemptsToCancelOrder() throws Exception {
        User admin = userRepository.save(createUser(UserRole.ADMIN));
        User customer = userRepository.save(createUser(UserRole.CUSTOMER));

        Order order = createOrder(customer, OrderStatus.PENDING);

        mockMvc.perform(patch(CANCEL_ORDER_URL, order.getId())
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(admin)))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldGetMyOrdersSuccessfully() throws Exception {
        User customer = userRepository.save(createUser(UserRole.CUSTOMER));

        Order firstOrder = createOrder(customer, OrderStatus.PENDING);
        createOrder(customer, OrderStatus.CONFIRMED);

        mockMvc.perform(get("/orders/my-orders")
                        .param("page", "0")
                        .param("size", "10")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(customer)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content.length()").value(2))
                .andExpect(jsonPath("$.data.page").value(0))
                .andExpect(jsonPath("$.data.size").value(10))
                .andExpect(jsonPath("$.data.totalElements").value(2))
                .andExpect(jsonPath("$.data.content[1].id").value(firstOrder.getId()));
    }

    @Test
    void shouldOnlyReturnCurrentCustomerOrders() throws Exception {
        User customer = userRepository.save(createUser(UserRole.CUSTOMER));
        User anotherCustomer = userRepository.save(createUser(UserRole.CUSTOMER));

        createOrder(customer, OrderStatus.PENDING);
        createOrder(anotherCustomer, OrderStatus.CONFIRMED);

        mockMvc.perform(get("/orders/my-orders")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(customer)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content.length()").value(1))
                .andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.content[0].orderStatus").value("PENDING"));
    }

    @Test
    void shouldFilterMyOrdersByStatus() throws Exception {
        User customer = userRepository.save(createUser(UserRole.CUSTOMER));

        createOrder(customer, OrderStatus.PENDING);
        createOrder(customer, OrderStatus.CONFIRMED);
        createOrder(customer, OrderStatus.DELIVERED);

        mockMvc.perform(get("/orders/my-orders")
                        .param("status", "CONFIRMED")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(customer)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content.length()").value(1))
                .andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.content[0].orderStatus").value("CONFIRMED"));
    }

    @Test
    void shouldReturnBadRequestWhenPaginationParametersAreInvalid() throws Exception {
        User customer = userRepository.save(createUser(UserRole.CUSTOMER));

        mockMvc.perform(get("/orders/my-orders")
                        .param("page", "-1")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(customer)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));

        mockMvc.perform(get("/orders/my-orders")
                        .param("size", "51")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(customer)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));

        mockMvc.perform(get("/orders/my-orders")
                        .param("size", "0")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(customer)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void shouldReturnBadRequestWhenOrderHistoryFiltersAreInvalid() throws Exception {
        User customer = userRepository.save(createUser(UserRole.CUSTOMER));

        mockMvc.perform(get("/orders/my-orders")
                        .param("status", "INVALID_STATUS")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(customer)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));

        mockMvc.perform(get("/orders/my-orders")
                        .param("sort", "invalidField")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(customer)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));

        mockMvc.perform(get("/orders/my-orders")
                        .param("direction", "INVALID")
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(customer)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void shouldGetOrderDetailSuccessfully() throws Exception {
        User customer = userRepository.save(createUser(UserRole.CUSTOMER));
        Product product = createProduct();

        Order order = createOrder(customer, OrderStatus.PENDING);
        createOrderItem(order, product);

        mockMvc.perform(get("/orders/{id}", order.getId())
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(customer)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(order.getId()))
                .andExpect(jsonPath("$.data.orderStatus").value("PENDING"))
                .andExpect(jsonPath("$.data.paymentStatus").value("UNPAID"))
                .andExpect(jsonPath("$.data.recipientName").value("Test Recipient"))
                .andExpect(jsonPath("$.data.items.length()").value(1))
                .andExpect(jsonPath("$.data.items[0].productId").value(product.getId()))
                .andExpect(jsonPath("$.data.items[0].productNameSnapshot")
                        .value("Product Name Snapshot"))
                .andExpect(jsonPath("$.data.items[0].skuSnapshot")
                        .value("SKU-SNAPSHOT-001"))
                .andExpect(jsonPath("$.data.items[0].unitPrice").value(100.00))
                .andExpect(jsonPath("$.data.items[0].quantity").value(2))
                .andExpect(jsonPath("$.data.items[0].itemTotal").value(200.00));
    }

    @Test
    void shouldReturnNotFoundWhenOrderDoesNotExist() throws Exception {
        User customer = userRepository.save(createUser(UserRole.CUSTOMER));

        mockMvc.perform(get("/orders/{id}", 999999L)
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(customer)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void shouldReturnForbiddenWhenOrderBelongsToAnotherCustomer() throws Exception {
        User customer = userRepository.save(createUser(UserRole.CUSTOMER));
        User anotherCustomer = userRepository.save(createUser(UserRole.CUSTOMER));
        Order order = createOrder(anotherCustomer, OrderStatus.PENDING);

        mockMvc.perform(get("/orders/{id}", order.getId())
                        .header(HttpHeaders.AUTHORIZATION, bearerToken(customer)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.success").value(false));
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

    private Order createOrder(User customer, OrderStatus orderStatus) {
        Order order = new Order(
                customer,
                new BigDecimal("200.00"),
                "Test Recipient",
                "0912345678",
                "Test Address",
                "Hanoi",
                "Cau Giay",
                "Dich Vong",
                orderStatus,
                PaymentStatus.UNPAID
        );

        return orderRepository.save(order);
    }

    private OrderItem createOrderItem(Order order, Product product) {
        OrderItem orderItem = new OrderItem(
                order,
                product,
                "Product Name Snapshot",
                "SKU-SNAPSHOT-001",
                new BigDecimal("100.00"),
                2,
                new BigDecimal("200.00")
        );

        return orderItemRepository.save(orderItem);
    }
}

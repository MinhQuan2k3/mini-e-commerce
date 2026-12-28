package com.miniecommerce.backend.cart.service;

import com.miniecommerce.backend.cart.dto.AddToCartRequest;
import com.miniecommerce.backend.cart.dto.CartItemMutationResponse;
import com.miniecommerce.backend.cart.dto.CartItemUnavailableReason;
import com.miniecommerce.backend.cart.dto.CartResponse;
import com.miniecommerce.backend.cart.dto.UpdateCartItemRequest;
import com.miniecommerce.backend.cart.entity.Cart;
import com.miniecommerce.backend.cart.entity.CartItem;
import com.miniecommerce.backend.cart.repository.CartItemRepository;
import com.miniecommerce.backend.cart.repository.CartRepository;
import com.miniecommerce.backend.common.exception.ConflictException;
import com.miniecommerce.backend.common.exception.ResourceNotFoundException;
import com.miniecommerce.backend.product.entity.Product;
import com.miniecommerce.backend.product.entity.ProductStatus;
import com.miniecommerce.backend.product.repository.ProductRepository;
import com.miniecommerce.backend.user.entity.User;
import com.miniecommerce.backend.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

class CartServiceTest {

    private static final Long CUSTOMER_ID = 1L;
    private static final Long CART_ID = 10L;
    private static final Long PRODUCT_ID = 100L;

    private CartRepository cartRepository;
    private CartItemRepository cartItemRepository;
    private ProductRepository productRepository;
    private UserRepository userRepository;
    private CartService cartService;

    private User customer;
    private Cart cart;

    @BeforeEach
    void setUp() {
        cartRepository = mock(CartRepository.class);
        cartItemRepository = mock(CartItemRepository.class);
        productRepository = mock(ProductRepository.class);
        userRepository = mock(UserRepository.class);

        cartService = new CartService(
                cartRepository,
                cartItemRepository,
                productRepository,
                userRepository
        );

        customer = mock(User.class);
        cart = createCart(CART_ID);

        when(userRepository.findByIdForUpdate(CUSTOMER_ID))
                .thenReturn(Optional.of(customer));
    }

    @Test
    void shouldGetExistingCartSuccessfully() {
        Product product = createProduct(
                PRODUCT_ID,
                ProductStatus.ACTIVE,
                10,
                "20.00"
        );

        CartItem cartItem = new CartItem(cart, product, 2);

        when(cartRepository.findByCustomerId(CUSTOMER_ID))
                .thenReturn(Optional.of(cart));
        when(cartItemRepository.findAllByCartIdOrderByIdAsc(CART_ID))
                .thenReturn(List.of(cartItem));

        CartResponse response = cartService.getCart(CUSTOMER_ID);

        assertEquals(CART_ID, response.id());
        assertEquals(1, response.items().size());
        assertEquals(new BigDecimal("40.00"), response.totalAmount());
        assertTrue(response.checkoutAllowed());

        verify(cartRepository).findByCustomerId(CUSTOMER_ID);
        verify(cartItemRepository).findAllByCartIdOrderByIdAsc(CART_ID);
        verify(userRepository).findByIdForUpdate(CUSTOMER_ID);
    }

    @Test
    void shouldCreateCartWhenCustomerDoesNotHaveOne() {
        when(cartRepository.findByCustomerId(CUSTOMER_ID))
                .thenReturn(Optional.empty());
        when(cartRepository.save(any(Cart.class)))
                .thenAnswer(invocation -> {
                    Cart savedCart = invocation.getArgument(0);
                    setId(savedCart, CART_ID);
                    return savedCart;
                });
        when(cartItemRepository.findAllByCartIdOrderByIdAsc(CART_ID))
                .thenReturn(List.of());

        CartResponse response = cartService.getCart(CUSTOMER_ID);

        assertEquals(CART_ID, response.id());
        assertTrue(response.items().isEmpty());
        assertEquals(BigDecimal.ZERO, response.totalAmount());
        assertFalse(response.checkoutAllowed());

        verify(userRepository).findByIdForUpdate(CUSTOMER_ID);
        verify(cartRepository).save(any(Cart.class));
    }

    @Test
    void shouldAddNewProductToCartSuccessfully() {
        Product product = createProduct(
                PRODUCT_ID,
                ProductStatus.ACTIVE,
                10,
                "25.00"
        );

        when(cartRepository.findByCustomerId(CUSTOMER_ID))
                .thenReturn(Optional.of(cart));
        when(productRepository.findById(PRODUCT_ID))
                .thenReturn(Optional.of(product));
        when(cartItemRepository.findByCartIdAndProductId(
                CART_ID,
                PRODUCT_ID
        )).thenReturn(Optional.empty());

        CartItemMutationResponse response = cartService.addProduct(
                CUSTOMER_ID,
                new AddToCartRequest(PRODUCT_ID, 3)
        );

        assertEquals(PRODUCT_ID, response.productId());
        assertEquals(3, response.quantity());
        assertEquals(new BigDecimal("75.00"), response.subtotal());

        assertNotNull(cart.getUpdatedAt());

        verify(cartItemRepository).save(argThat(cartItem ->
                cartItem.getCart() == cart
                        && cartItem.getProduct() == product
                        && cartItem.getQuantity() == 3
        ));
    }

    @Test
    void shouldAccumulateQuantityWhenProductAlreadyExistsInCart() {
        Product product = createProduct(
                PRODUCT_ID,
                ProductStatus.ACTIVE,
                10,
                "25.00"
        );

        CartItem existingCartItem = new CartItem(cart, product, 2);

        when(cartRepository.findByCustomerId(CUSTOMER_ID))
                .thenReturn(Optional.of(cart));
        when(productRepository.findById(PRODUCT_ID))
                .thenReturn(Optional.of(product));
        when(cartItemRepository.findByCartIdAndProductId(
                CART_ID,
                PRODUCT_ID
        )).thenReturn(Optional.of(existingCartItem));

        CartItemMutationResponse response = cartService.addProduct(
                CUSTOMER_ID,
                new AddToCartRequest(PRODUCT_ID, 3)
        );

        assertEquals(5, existingCartItem.getQuantity());
        assertEquals(5, response.quantity());
        assertEquals(new BigDecimal("125.00"), response.subtotal());

        assertNotNull(cart.getUpdatedAt());

        verify(cartItemRepository, never()).save(any(CartItem.class));
    }

    @Test
    void shouldNotChangeExistingQuantityWhenAccumulatedQuantityExceedsStock() {
        Product product = createProduct(
                PRODUCT_ID,
                ProductStatus.ACTIVE,
                5,
                "25.00"
        );

        CartItem existingCartItem = new CartItem(cart, product, 3);

        when(cartRepository.findByCustomerId(CUSTOMER_ID))
                .thenReturn(Optional.of(cart));
        when(productRepository.findById(PRODUCT_ID))
                .thenReturn(Optional.of(product));
        when(cartItemRepository.findByCartIdAndProductId(
                CART_ID,
                PRODUCT_ID
        )).thenReturn(Optional.of(existingCartItem));

        assertThrows(
                ConflictException.class,
                () -> cartService.addProduct(
                        CUSTOMER_ID,
                        new AddToCartRequest(PRODUCT_ID, 3)
                )
        );

        assertEquals(3, existingCartItem.getQuantity());

        verify(cartItemRepository, never()).save(any(CartItem.class));
    }

    @Test
    void shouldThrowConflictExceptionWhenAddingInactiveProduct() {
        Product product = createProduct(
                PRODUCT_ID,
                ProductStatus.INACTIVE,
                10,
                "25.00"
        );

        when(cartRepository.findByCustomerId(CUSTOMER_ID))
                .thenReturn(Optional.of(cart));
        when(productRepository.findById(PRODUCT_ID))
                .thenReturn(Optional.of(product));

        assertThrows(
                ConflictException.class,
                () -> cartService.addProduct(
                        CUSTOMER_ID,
                        new AddToCartRequest(PRODUCT_ID, 1)
                )
        );

        verify(cartItemRepository, never()).save(any(CartItem.class));
        verify(cartItemRepository, never())
                .findByCartIdAndProductId(CART_ID, PRODUCT_ID);
    }

    @Test
    void shouldThrowConflictExceptionWhenNewQuantityExceedsStock() {
        Product product = createProduct(
                PRODUCT_ID,
                ProductStatus.ACTIVE,
                2,
                "25.00"
        );

        when(cartRepository.findByCustomerId(CUSTOMER_ID))
                .thenReturn(Optional.of(cart));
        when(productRepository.findById(PRODUCT_ID))
                .thenReturn(Optional.of(product));
        when(cartItemRepository.findByCartIdAndProductId(
                CART_ID,
                PRODUCT_ID
        )).thenReturn(Optional.empty());

        assertThrows(
                ConflictException.class,
                () -> cartService.addProduct(
                        CUSTOMER_ID,
                        new AddToCartRequest(PRODUCT_ID, 3)
                )
        );

        verify(cartItemRepository, never()).save(any(CartItem.class));
    }

    @Test
    void shouldUpdateCartItemQuantitySuccessfully() {
        Product product = createProduct(
                PRODUCT_ID,
                ProductStatus.ACTIVE,
                10,
                "20.00"
        );

        CartItem cartItem = new CartItem(cart, product, 2);

        when(cartRepository.findByCustomerId(CUSTOMER_ID))
                .thenReturn(Optional.of(cart));
        when(cartItemRepository.findByCartIdAndProductId(
                CART_ID,
                PRODUCT_ID
        )).thenReturn(Optional.of(cartItem));

        CartItemMutationResponse response = cartService.updateCartItem(
                CUSTOMER_ID,
                PRODUCT_ID,
                new UpdateCartItemRequest(4)
        );

        assertEquals(4, cartItem.getQuantity());
        assertEquals(4, response.quantity());
        assertEquals(new BigDecimal("80.00"), response.subtotal());

        assertNotNull(cart.getUpdatedAt());
    }

    @Test
    void shouldThrowConflictExceptionWhenUpdatingQuantityBeyondStock() {
        Product product = createProduct(
                PRODUCT_ID,
                ProductStatus.ACTIVE,
                3,
                "20.00"
        );

        CartItem cartItem = new CartItem(cart, product, 2);

        when(cartRepository.findByCustomerId(CUSTOMER_ID))
                .thenReturn(Optional.of(cart));
        when(cartItemRepository.findByCartIdAndProductId(
                CART_ID,
                PRODUCT_ID
        )).thenReturn(Optional.of(cartItem));

        assertThrows(
                ConflictException.class,
                () -> cartService.updateCartItem(
                        CUSTOMER_ID,
                        PRODUCT_ID,
                        new UpdateCartItemRequest(4)
                )
        );

        assertEquals(2, cartItem.getQuantity());
    }

    @Test
    void shouldRemoveCartItemSuccessfully() {
        Product product = createProduct(
                PRODUCT_ID,
                ProductStatus.ACTIVE,
                10,
                "20.00"
        );

        CartItem cartItem = new CartItem(cart, product, 2);

        when(cartRepository.findByCustomerId(CUSTOMER_ID))
                .thenReturn(Optional.of(cart));
        when(cartItemRepository.findByCartIdAndProductId(
                CART_ID,
                PRODUCT_ID
        )).thenReturn(Optional.of(cartItem));

        assertDoesNotThrow(() ->
                cartService.removeCartItem(CUSTOMER_ID, PRODUCT_ID)
        );

        assertNotNull(cart.getUpdatedAt());

        verify(cartItemRepository).delete(cartItem);
    }

    @Test
    void shouldThrowNotFoundWhenCartItemDoesNotBelongToCustomerCart() {
        when(cartRepository.findByCustomerId(CUSTOMER_ID))
                .thenReturn(Optional.of(cart));
        when(cartItemRepository.findByCartIdAndProductId(
                CART_ID,
                PRODUCT_ID
        )).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> cartService.removeCartItem(CUSTOMER_ID, PRODUCT_ID)
        );

        verify(cartItemRepository, never()).delete(any(CartItem.class));
    }

    @Test
    void shouldCalculateUnavailableReasonsAndTotalAmountCorrectly() {
        Product activeProduct = createProduct(
                101L,
                ProductStatus.ACTIVE,
                10,
                "10.00"
        );

        Product inactiveProduct = createProduct(
                102L,
                ProductStatus.INACTIVE,
                10,
                "20.00"
        );

        Product outOfStockProduct = createProduct(
                103L,
                ProductStatus.ACTIVE,
                0,
                "30.00"
        );

        Product exceedsStockProduct = createProduct(
                104L,
                ProductStatus.ACTIVE,
                2,
                "40.00"
        );

        List<CartItem> cartItems = List.of(
                new CartItem(cart, activeProduct, 2),
                new CartItem(cart, inactiveProduct, 1),
                new CartItem(cart, outOfStockProduct, 1),
                new CartItem(cart, exceedsStockProduct, 3)
        );

        when(cartRepository.findByCustomerId(CUSTOMER_ID))
                .thenReturn(Optional.of(cart));
        when(cartItemRepository.findAllByCartIdOrderByIdAsc(CART_ID))
                .thenReturn(cartItems);

        CartResponse response = cartService.getCart(CUSTOMER_ID);

        assertEquals(4, response.items().size());

        assertTrue(response.items().get(0).available());
        assertNull(response.items().get(0).unavailableReason());

        assertFalse(response.items().get(1).available());
        assertEquals(
                CartItemUnavailableReason.INACTIVE,
                response.items().get(1).unavailableReason()
        );

        assertFalse(response.items().get(2).available());
        assertEquals(
                CartItemUnavailableReason.OUT_OF_STOCK,
                response.items().get(2).unavailableReason()
        );

        assertFalse(response.items().get(3).available());
        assertEquals(
                CartItemUnavailableReason.EXCEEDS_STOCK,
                response.items().get(3).unavailableReason()
        );

        assertEquals(new BigDecimal("20.00"), response.totalAmount());
        assertFalse(response.checkoutAllowed());
    }

    @Test
    void shouldAllowCheckoutWhenCartIsNotEmptyAndAllItemsAreAvailable() {
        Product firstProduct = createProduct(
                101L,
                ProductStatus.ACTIVE,
                10,
                "10.00"
        );

        Product secondProduct = createProduct(
                102L,
                ProductStatus.ACTIVE,
                5,
                "20.00"
        );

        when(cartRepository.findByCustomerId(CUSTOMER_ID))
                .thenReturn(Optional.of(cart));
        when(cartItemRepository.findAllByCartIdOrderByIdAsc(CART_ID))
                .thenReturn(List.of(
                        new CartItem(cart, firstProduct, 2),
                        new CartItem(cart, secondProduct, 3)
                ));

        CartResponse response = cartService.getCart(CUSTOMER_ID);

        assertEquals(new BigDecimal("80.00"), response.totalAmount());
        assertTrue(response.checkoutAllowed());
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
            String price
    ) {
        Product product = mock(Product.class);

        when(product.getId()).thenReturn(id);
        when(product.getStatus()).thenReturn(status);
        when(product.getStockQuantity()).thenReturn(stockQuantity);
        when(product.getPrice()).thenReturn(new BigDecimal(price));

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

package com.miniecommerce.backend.cart.service;

import com.miniecommerce.backend.cart.dto.AddToCartRequest;
import com.miniecommerce.backend.cart.dto.CartItemMutationResponse;
import com.miniecommerce.backend.cart.dto.CartItemResponse;
import com.miniecommerce.backend.cart.dto.CartItemUnavailableReason;
import com.miniecommerce.backend.cart.dto.CartResponse;
import com.miniecommerce.backend.cart.dto.UpdateCartItemRequest;
import com.miniecommerce.backend.cart.entity.Cart;
import com.miniecommerce.backend.cart.entity.CartItem;
import com.miniecommerce.backend.cart.repository.CartItemRepository;
import com.miniecommerce.backend.cart.repository.CartRepository;
import com.miniecommerce.backend.common.exception.ConflictException;
import com.miniecommerce.backend.common.exception.ResourceNotFoundException;
import com.miniecommerce.backend.common.exception.UnauthorizedException;
import com.miniecommerce.backend.product.entity.Product;
import com.miniecommerce.backend.product.entity.ProductStatus;
import com.miniecommerce.backend.product.repository.ProductRepository;
import com.miniecommerce.backend.user.entity.User;
import com.miniecommerce.backend.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public CartService(
            CartRepository cartRepository,
            CartItemRepository cartItemRepository,
            ProductRepository productRepository,
            UserRepository userRepository
    ) {
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    public CartResponse getCart(Long customerId) {
        Cart cart = getOrCreateCart(customerId);
        List<CartItem> cartItems = cartItemRepository.findAllByCartIdOrderByIdAsc(cart.getId());

        List<CartItemResponse> itemResponses = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;
        boolean allItemsAvailable = !cartItems.isEmpty();

        for (CartItem cartItem : cartItems) {
            CartItemUnavailableReason unavailableReason =
                    determineUnavailableReason(cartItem);

            boolean available = unavailableReason == null;

            CartItemResponse itemResponse = CartItemResponse.fromEntity(
                    cartItem,
                    available,
                    unavailableReason
            );

            itemResponses.add(itemResponse);

            if (available) {
                totalAmount = totalAmount.add(itemResponse.subtotal());
            } else {
                allItemsAvailable = false;
            }
        }

        return new CartResponse(
                cart.getId(),
                itemResponses,
                totalAmount,
                allItemsAvailable,
                cart.getUpdatedAt()
        );
    }

    public CartItemMutationResponse addProduct(
            Long customerId,
            AddToCartRequest request
    ) {
        Cart cart = getOrCreateCart(customerId);
        Product product = findProductById(request.productId());

        validateProductActive(product);

        CartItem existingCartItem = cartItemRepository
                .findByCartIdAndProductId(cart.getId(), product.getId())
                .orElse(null);

        int newQuantity = request.quantity();

        if (existingCartItem != null) {
            long accumulatedQuantity =
                    (long) existingCartItem.getQuantity() + request.quantity();

            if (accumulatedQuantity > product.getStockQuantity()) {
                throw new ConflictException(
                        "Requested quantity exceeds available stock"
                );
            }

            newQuantity = (int) accumulatedQuantity;
            existingCartItem.setQuantity(newQuantity);
        } else {
            validateQuantityAgainstStock(newQuantity, product);

            CartItem newCartItem = new CartItem(cart, product, newQuantity);
            cartItemRepository.save(newCartItem);
        }

        cart.markUpdated();

        return createMutationResponse(product, newQuantity);
    }

    public CartItemMutationResponse updateCartItem(
            Long customerId,
            Long productId,
            UpdateCartItemRequest request
    ) {
        Cart cart = findCartByCustomerId(customerId);

        CartItem cartItem = findCartItem(cart.getId(), productId);
        Product product = cartItem.getProduct();

        validateProductActive(product);
        validateQuantityAgainstStock(request.quantity(), product);

        cartItem.setQuantity(request.quantity());

        cart.markUpdated();

        return createMutationResponse(product, request.quantity());
    }

    public void removeCartItem(Long customerId, Long productId) {
        Cart cart = findCartByCustomerId(customerId);
        CartItem cartItem = findCartItem(cart.getId(), productId);

        cartItemRepository.delete(cartItem);

        cart.markUpdated();
    }

    private Cart getOrCreateCart(Long customerId) {
        return cartRepository.findByCustomerId(customerId)
                .orElseGet(() -> {
                    User customer = userRepository.findById(customerId)
                            .orElseThrow(() ->
                                    new UnauthorizedException("Invalid access token")
                            );

                    return cartRepository.save(new Cart(customer));
                });
    }

    private Cart findCartByCustomerId(Long customerId) {
        return cartRepository.findByCustomerId(customerId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Cart not found")
                );
    }

    private CartItem findCartItem(Long cartId, Long productId) {
        return cartItemRepository
                .findByCartIdAndProductId(cartId, productId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Cart item not found")
                );
    }

    private Product findProductById(Long productId) {
        return productRepository.findById(productId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Product not found with id: " + productId
                        )
                );
    }

    private void validateProductActive(Product product) {
        if (product.getStatus() != ProductStatus.ACTIVE) {
            throw new ConflictException("Product is inactive");
        }
    }

    private void validateQuantityAgainstStock(
            int quantity,
            Product product
    ) {
        if (quantity > product.getStockQuantity()) {
            throw new ConflictException(
                    "Requested quantity exceeds available stock"
            );
        }
    }

    private CartItemUnavailableReason determineUnavailableReason(
            CartItem cartItem
    ) {
        Product product = cartItem.getProduct();

        if (product.getStatus() != ProductStatus.ACTIVE) {
            return CartItemUnavailableReason.INACTIVE;
        }

        if (product.getStockQuantity() <= 0) {
            return CartItemUnavailableReason.OUT_OF_STOCK;
        }

        if (cartItem.getQuantity() > product.getStockQuantity()) {
            return CartItemUnavailableReason.EXCEEDS_STOCK;
        }

        return null;
    }

    private CartItemMutationResponse createMutationResponse(
            Product product,
            int quantity
    ) {
        BigDecimal subtotal = product.getPrice()
                .multiply(BigDecimal.valueOf(quantity));

        return new CartItemMutationResponse(
                product.getId(),
                quantity,
                subtotal
        );
    }
}

package com.miniecommerce.backend.product.service;

import com.miniecommerce.backend.category.entity.Category;
import com.miniecommerce.backend.common.exception.BadRequestException;
import com.miniecommerce.backend.common.exception.ResourceNotFoundException;
import com.miniecommerce.backend.product.dto.ProductDetailResponse;
import com.miniecommerce.backend.product.dto.ProductListResponse;
import com.miniecommerce.backend.product.entity.Product;
import com.miniecommerce.backend.product.entity.ProductStatus;
import com.miniecommerce.backend.product.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ProductServiceTest {

    private ProductRepository productRepository;
    private ProductService productService;

    @BeforeEach
    void setUp() {
        productRepository = mock(ProductRepository.class);
        productService = new ProductService(productRepository);
    }

    private Category createCategory(Long id, String name) {
        Category category = mock(Category.class);
        when(category.getId()).thenReturn(id);
        when(category.getName()).thenReturn(name);
        return category;
    }

    private Product createProduct(Category category) {
        return new Product(
                "SKU-001",
                "Keyboard",
                "Mechanical keyboard",
                new BigDecimal("500000.00"),
                20,
                "https://example.com/keyboard.jpg",
                category,
                ProductStatus.ACTIVE
        );
    }

    @Test
    void shouldReturnPaginatedProductsWithDefaultSorting() {
        Page<Product> productPage = new PageImpl<>(
                List.of(),
                Pageable.ofSize(10),
                0
        );

        when(productRepository.findAll(
                any(Specification.class),
                org.mockito.ArgumentMatchers.<Pageable>any()
        )).thenReturn(productPage);

        var result = productService.getProducts(
                null, null, null, null, null, null, null, null
        );

        assertEquals(0, result.page());
        assertEquals(10, result.size());
        assertEquals(0, result.totalElements());
        assertEquals(0, result.totalPages());

        verify(productRepository).findAll(
                any(Specification.class),
                org.mockito.ArgumentMatchers.<Pageable>argThat(pageable ->
                        pageable.getPageNumber() == 0
                                && pageable.getPageSize() == 10
                                && pageable.getSort().getOrderFor("createdAt") != null
                                && pageable.getSort()
                                .getOrderFor("createdAt")
                                .getDirection() == Sort.Direction.ASC
                )
        );
    }

    @Test
    void shouldReturnMappedProductsWhenProductsExist() {
        Category category = createCategory(1L, "Electronics");
        Product product = createProduct(category);

        Page<Product> productPage = new PageImpl<>(
                List.of(product),
                Pageable.ofSize(10),
                1
        );

        when(productRepository.findAll(
                any(Specification.class),
                org.mockito.ArgumentMatchers.<Pageable>any()
        )).thenReturn(productPage);

        var result = productService.getProducts(
                null, null, null, null, null, null, 0, 10
        );

        assertEquals(1, result.totalElements());
        assertEquals(1, result.content().size());

        ProductListResponse response = result.content().get(0);

        assertEquals("SKU-001", response.sku());
        assertEquals("Keyboard", response.name());
        assertEquals(new BigDecimal("500000.00"), response.price());
        assertEquals(20, response.stockQuantity());
        assertEquals(ProductStatus.ACTIVE, response.status());
        assertEquals(1L, response.category().id());
        assertEquals("Electronics", response.category().name());
    }

    @Test
    void shouldApplyCustomPaginationAndSorting() {
        Page<Product> productPage = new PageImpl<>(
                List.of(),
                Pageable.ofSize(20),
                0
        );

        when(productRepository.findAll(
                any(Specification.class),
                org.mockito.ArgumentMatchers.<Pageable>any()
        )).thenReturn(productPage);

        productService.getProducts(
                "keyboard",
                1L,
                new BigDecimal("100000"),
                new BigDecimal("1000000"),
                "price",
                "DESC",
                2,
                20
        );

        verify(productRepository).findAll(
                any(Specification.class),
                org.mockito.ArgumentMatchers.<Pageable>argThat(pageable ->
                        pageable.getPageNumber() == 2
                                && pageable.getPageSize() == 20
                                && pageable.getSort().getOrderFor("price") != null
                                && pageable.getSort()
                                .getOrderFor("price")
                                .getDirection() == Sort.Direction.DESC
                )
        );
    }

    @Test
    void shouldThrowBadRequestExceptionWhenPageIsNegative() {
        assertThrows(
                BadRequestException.class,
                () -> productService.getProducts(
                        null, null, null, null, null, null, -1, 10
                )
        );

        verifyNoInteractions(productRepository);
    }

    @Test
    void shouldThrowBadRequestExceptionWhenPageSizeIsInvalid() {
        assertThrows(
                BadRequestException.class,
                () -> productService.getProducts(
                        null, null, null, null, null, null, 0, 0
                )
        );

        verifyNoInteractions(productRepository);
    }

    @Test
    void shouldThrowBadRequestExceptionWhenPageSizeExceedsMaximum() {
        assertThrows(
                BadRequestException.class,
                () -> productService.getProducts(
                        null, null, null, null, null, null, 0, 51
                )
        );

        verifyNoInteractions(productRepository);
    }

    @Test
    void shouldThrowBadRequestExceptionWhenCategoryIdIsInvalid() {
        assertThrows(
                BadRequestException.class,
                () -> productService.getProducts(
                        null, 0L, null, null, null, null, 0, 10
                )
        );

        verifyNoInteractions(productRepository);
    }

    @Test
    void shouldThrowBadRequestExceptionWhenMinPriceIsNegative() {
        assertThrows(
                BadRequestException.class,
                () -> productService.getProducts(
                        null, null, new BigDecimal("-1"), null,
                        null, null, 0, 10
                )
        );

        verifyNoInteractions(productRepository);
    }

    @Test
    void shouldThrowBadRequestExceptionWhenMaxPriceIsNegative() {
        assertThrows(
                BadRequestException.class,
                () -> productService.getProducts(
                        null, null, null, new BigDecimal("-1"),
                        null, null, 0, 10
                )
        );

        verifyNoInteractions(productRepository);
    }

    @Test
    void shouldThrowBadRequestExceptionWhenMinPriceExceedsMaxPrice() {
        assertThrows(
                BadRequestException.class,
                () -> productService.getProducts(
                        null,
                        null,
                        new BigDecimal("1000000"),
                        new BigDecimal("500000"),
                        null,
                        null,
                        0,
                        10
                )
        );

        verifyNoInteractions(productRepository);
    }

    @Test
    void shouldThrowBadRequestExceptionWhenSortFieldIsInvalid() {
        assertThrows(
                BadRequestException.class,
                () -> productService.getProducts(
                        null, null, null, null,
                        "invalidField", null, 0, 10
                )
        );

        verifyNoInteractions(productRepository);
    }

    @Test
    void shouldThrowBadRequestExceptionWhenDirectionIsInvalid() {
        assertThrows(
                BadRequestException.class,
                () -> productService.getProducts(
                        null, null, null, null,
                        null, "INVALID", 0, 10
                )
        );

        verifyNoInteractions(productRepository);
    }

    @Test
    void shouldReturnProductDetailIncludingInactiveProduct() {
        Category category = createCategory(1L, "Electronics");
        Product product = createProduct(category);
        product.setStatus(ProductStatus.INACTIVE);

        when(productRepository.findById(1L))
                .thenReturn(Optional.of(product));

        ProductDetailResponse response = productService.getProductById(1L);

        assertEquals("SKU-001", response.sku());
        assertEquals("Keyboard", response.name());
        assertEquals(ProductStatus.INACTIVE, response.status());
        assertEquals(1L, response.category().id());
        assertEquals("Electronics", response.category().name());

        verify(productRepository).findById(1L);
    }

    @Test
    void shouldThrowResourceNotFoundExceptionWhenProductDoesNotExist() {
        when(productRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> productService.getProductById(99L)
        );

        verify(productRepository).findById(99L);
    }

    @Test
    void shouldThrowBadRequestExceptionWhenProductIdIsInvalid() {
        assertThrows(
                BadRequestException.class,
                () -> productService.getProductById(0L)
        );

        verifyNoInteractions(productRepository);
    }
}

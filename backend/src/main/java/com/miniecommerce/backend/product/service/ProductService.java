package com.miniecommerce.backend.product.service;

import com.miniecommerce.backend.common.exception.BadRequestException;
import com.miniecommerce.backend.common.exception.ResourceNotFoundException;
import com.miniecommerce.backend.common.response.PageResponse;
import com.miniecommerce.backend.product.dto.ProductDetailResponse;
import com.miniecommerce.backend.product.dto.ProductListResponse;
import com.miniecommerce.backend.product.entity.Product;
import com.miniecommerce.backend.product.entity.ProductStatus;
import com.miniecommerce.backend.product.repository.ProductRepository;
import com.miniecommerce.backend.product.specification.ProductSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class ProductService {

    private static final int DEFAULT_PAGE = 0;
    private static final int DEFAULT_SIZE = 10;
    private static final int MAX_SIZE = 50;
    private static final String DEFAULT_SORT = "createdAt";
    private static final String DEFAULT_DIRECTION = "ASC";

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "name",
            "price",
            "createdAt"
    );

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public PageResponse<ProductListResponse> getProducts(
            String keyword,
            Long categoryId,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            String sort,
            String direction,
            Integer page,
            Integer size
    ) {
        int pageNumber = page == null ? DEFAULT_PAGE : page;
        int pageSize = size == null ? DEFAULT_SIZE : size;

        validatePagination(pageNumber, pageSize);
        validateFilters(categoryId, minPrice, maxPrice);

        String sortField = sort == null ? DEFAULT_SORT : sort.trim();

        if (!ALLOWED_SORT_FIELDS.contains(sortField)) {
            throw new BadRequestException("Invalid sort field");
        }

        String sortDirection = direction == null
                ? DEFAULT_DIRECTION
                : direction.trim().toUpperCase(Locale.ROOT);

        Sort.Direction sortOrder;

        try {
            sortOrder = Sort.Direction.valueOf(sortDirection);
        } catch (IllegalArgumentException exception) {
            throw new BadRequestException("Direction must be ASC or DESC");
        }

        Pageable pageable = PageRequest.of(
                pageNumber,
                pageSize,
                Sort.by(sortOrder, sortField)
        );

        Specification<Product> specification = Specification
                .where(ProductSpecification.hasStatus(ProductStatus.ACTIVE))
                .and(ProductSpecification.hasKeyword(keyword))
                .and(ProductSpecification.hasCategoryId(categoryId))
                .and(ProductSpecification.hasMinPrice(minPrice))
                .and(ProductSpecification.hasMaxPrice(maxPrice));

        Page<Product> productPage = productRepository.findAll(
                specification,
                pageable
        );

        return PageResponse.from(
                productPage.map(ProductListResponse::fromEntity)
        );
    }

    public ProductDetailResponse getProductById(Long id) {
        if (id == null || id <= 0) {
            throw new BadRequestException("Product ID must be greater than 0");
        }

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product not found with id: " + id
                ));

        return ProductDetailResponse.fromEntity(product);
    }

    private void validatePagination(int page, int size) {
        if (page < 0) {
            throw new BadRequestException(
                    "Page must be greater than or equal to 0"
            );
        }

        if (size <= 0 || size > MAX_SIZE) {
            throw new BadRequestException(
                    "Size must be between 1 and 50"
            );
        }
    }

    private void validateFilters(
            Long categoryId,
            BigDecimal minPrice,
            BigDecimal maxPrice
    ) {
        if (categoryId != null && categoryId <= 0) {
            throw new BadRequestException(
                    "Category ID must be greater than 0"
            );
        }

        if (minPrice != null && minPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new BadRequestException(
                    "Minimum price must be greater than or equal to 0"
            );
        }

        if (maxPrice != null && maxPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new BadRequestException(
                    "Maximum price must be greater than or equal to 0"
            );
        }

        if (minPrice != null
                && maxPrice != null
                && minPrice.compareTo(maxPrice) > 0) {
            throw new BadRequestException(
                    "Minimum price must not exceed maximum price"
            );
        }
    }
}

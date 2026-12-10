package com.miniecommerce.backend.product.controller;

import com.miniecommerce.backend.common.response.ApiResponse;
import com.miniecommerce.backend.common.response.PageResponse;
import com.miniecommerce.backend.product.dto.ProductDetailResponse;
import com.miniecommerce.backend.product.dto.ProductListResponse;
import com.miniecommerce.backend.product.service.ProductService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RestController
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<ProductListResponse>>> getProducts(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) String sort,
            @RequestParam(required = false) String direction,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size
    ) {
        PageResponse<ProductListResponse> response = productService.getProducts(
                keyword,
                categoryId,
                minPrice,
                maxPrice,
                sort,
                direction,
                page,
                size
        );

        return ResponseEntity.ok(
                ApiResponse.success("Products retrieved successfully", response)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductDetailResponse>> getProductById(
            @PathVariable Long id
    ) {
        ProductDetailResponse response = productService.getProductById(id);

        return ResponseEntity.ok(
                ApiResponse.success("Product retrieved successfully", response)
        );
    }
}

package com.miniecommerce.backend.product.controller;

import com.miniecommerce.backend.category.entity.Category;
import com.miniecommerce.backend.category.entity.CategoryStatus;
import com.miniecommerce.backend.category.repository.CategoryRepository;
import com.miniecommerce.backend.product.entity.Product;
import com.miniecommerce.backend.product.entity.ProductStatus;
import com.miniecommerce.backend.product.repository.ProductRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.PersistenceContext;

import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ProductControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ProductRepository productRepository;

    @PersistenceContext
    private EntityManager entityManager;

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    @Test
    void shouldReturnActiveProductsWithDefaultPagination() throws Exception {
        Category category = createCategory();

        createProduct(
                category,
                "Keyboard",
                "Mechanical keyboard",
                "KEYBOARD-" + UUID.randomUUID(),
                "500000.00",
                ProductStatus.ACTIVE
        );

        createProduct(
                category,
                "Mouse",
                "Wireless mouse",
                "MOUSE-" + UUID.randomUUID(),
                "300000.00",
                ProductStatus.ACTIVE
        );

        createProduct(
                category,
                "Inactive Product",
                "This product is inactive",
                "INACTIVE-" + UUID.randomUUID(),
                "200000.00",
                ProductStatus.INACTIVE
        );

        mockMvc.perform(get("/products")
                        .param("categoryId", category.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.page").value(0))
                .andExpect(jsonPath("$.data.size").value(10))
                .andExpect(jsonPath("$.data.totalElements").value(2))
                .andExpect(jsonPath("$.data.content.length()").value(2))
                .andExpect(jsonPath("$.data.content[0].status").value("ACTIVE"))
                .andExpect(jsonPath("$.data.content[1].status").value("ACTIVE"))
                .andExpect(jsonPath("$.data.content[*].name")
                        .value(org.hamcrest.Matchers.not(
                                org.hamcrest.Matchers.hasItem("Inactive Product")
                        )));
    }

    @Test
    void shouldFetchCategoryWithoutNPlusOneQueries() throws Exception {
        Category category1 = createCategory();
        Category category2 = createCategory();
        Category category3 = createCategory();

        createProduct(
                category1,
                "MO04 Product 1A",
                "MO04 query test",
                "MO04-" + UUID.randomUUID(),
                "100000.00",
                ProductStatus.ACTIVE
        );

        createProduct(
                category1,
                "MO04 Product 1B",
                "MO04 query test",
                "MO04-" + UUID.randomUUID(),
                "110000.00",
                ProductStatus.ACTIVE
        );

        createProduct(
                category2,
                "MO04 Product 2A",
                "MO04 query test",
                "MO04-" + UUID.randomUUID(),
                "120000.00",
                ProductStatus.ACTIVE
        );

        createProduct(
                category2,
                "MO04 Product 2B",
                "MO04 query test",
                "MO04-" + UUID.randomUUID(),
                "130000.00",
                ProductStatus.ACTIVE
        );

        createProduct(
                category3,
                "MO04 Product 3A",
                "MO04 query test",
                "MO04-" + UUID.randomUUID(),
                "140000.00",
                ProductStatus.ACTIVE
        );

        createProduct(
                category3,
                "MO04 Product 3B",
                "MO04 query test",
                "MO04-" + UUID.randomUUID(),
                "150000.00",
                ProductStatus.ACTIVE
        );

        entityManager.flush();
        entityManager.clear();

        SessionFactory sessionFactory =
                entityManagerFactory.unwrap(SessionFactory.class);
        Statistics statistics = sessionFactory.getStatistics();
        statistics.clear();

        mockMvc.perform(get("/products")
                .param("keyword", "MO04")
                .param("size", "50"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content.length()").value(6))
                .andExpect(jsonPath("$.data.content[*].category.name")
                        .value(org.hamcrest.Matchers.containsInAnyOrder(
                                category1.getName(),
                                category1.getName(),
                                category2.getName(),
                                category2.getName(),
                                category3.getName(),
                                category3.getName()
                        )));

        long queryCount = statistics.getPrepareStatementCount();

        System.out.println(
                "MO-04 optimized prepared statement count: " + queryCount
        );

        org.junit.jupiter.api.Assertions.assertTrue(
                queryCount <= 2,
                "Expected at most 2 queries after applying the fetch optimization, "
                        + "but got " + queryCount
        );
    }

    @Test
    void shouldSearchProductsByNameCaseInsensitively() throws Exception {
        Category category = createCategory();

        createProduct(
                category,
                "Mechanical Keyboard",
                "Gaming device",
                "KEYBOARD-" + UUID.randomUUID(),
                "500000.00",
                ProductStatus.ACTIVE
        );

        createProduct(
                category,
                "Wireless Mouse",
                "Office device",
                "MOUSE-" + UUID.randomUUID(),
                "300000.00",
                ProductStatus.ACTIVE
        );

        mockMvc.perform(get("/products")
                        .param("keyword", "mEcHaNiCaL"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.content[0].name")
                        .value("Mechanical Keyboard"));
    }

    @Test
    void shouldSearchProductsBySku() throws Exception {
        Category category = createCategory();
        String sku = "SEARCH-SKU-" + UUID.randomUUID();

        createProduct(
                category,
                "Test Product",
                "Product description",
                sku,
                "100000.00",
                ProductStatus.ACTIVE
        );

        mockMvc.perform(get("/products")
                        .param("keyword", sku))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.content[0].sku").value(sku));
    }

    @Test
    void shouldSearchProductsByDescription() throws Exception {
        Category category = createCategory();

        createProduct(
                category,
                "Test Product",
                "Premium mechanical gaming device",
                "DESCRIPTION-" + UUID.randomUUID(),
                "100000.00",
                ProductStatus.ACTIVE
        );

        mockMvc.perform(get("/products")
                        .param("keyword", "GAMING"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1));
    }

    @Test
    void shouldTreatPercentAsLiteralCharacterWhenSearchingProducts() throws Exception {
        Category category = createCategory();

        Product expectedProduct = createProduct(
                category,
                "Discount 50%",
                "Special offer",
                "SKU-" + UUID.randomUUID(),
                "100000.00",
                ProductStatus.ACTIVE
        );

        createProduct(
                category,
                "Discount 500",
                "Regular offer",
                "SKU-" + UUID.randomUUID(),
                "100000.00",
                ProductStatus.ACTIVE
        );

        mockMvc.perform(get("/products")
                        .param("keyword", "%"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.content[0].id")
                        .value(expectedProduct.getId()));
    }

    @Test
    void shouldTreatUnderscoreAsLiteralCharacterWhenSearchingProducts() throws Exception {
        Category category = createCategory();

        Product expectedProduct = createProduct(
                category,
                "Model_A",
                "Special model",
                "SKU-" + UUID.randomUUID(),
                "100000.00",
                ProductStatus.ACTIVE
        );

        createProduct(
                category,
                "ModelXA",
                "Regular model",
                "SKU-" + UUID.randomUUID(),
                "100000.00",
                ProductStatus.ACTIVE
        );

        mockMvc.perform(get("/products")
                        .param("keyword", "_"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.content[0].id")
                        .value(expectedProduct.getId()));
    }

    @Test
    void shouldTreatBackslashAsLiteralCharacterWhenSearchingProducts() throws Exception {
        Category category = createCategory();

        Product expectedProduct = createProduct(
                category,
                "Folder\\Backup",
                "Special folder",
                "SKU-" + UUID.randomUUID(),
                "100000.00",
                ProductStatus.ACTIVE
        );

        createProduct(
                category,
                "FolderBackup",
                "Regular folder",
                "SKU-" + UUID.randomUUID(),
                "100000.00",
                ProductStatus.ACTIVE
        );

        mockMvc.perform(get("/products")
                        .param("keyword", "\\"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.content[0].id")
                        .value(expectedProduct.getId()));
    }

    @Test
    void shouldFilterProductsByCategory() throws Exception {
        Category firstCategory = createCategory();
        Category secondCategory = createCategory();

        createProduct(
                firstCategory,
                "Product One",
                "First category product",
                "CATEGORY-1-" + UUID.randomUUID(),
                "100000.00",
                ProductStatus.ACTIVE
        );

        createProduct(
                secondCategory,
                "Product Two",
                "Second category product",
                "CATEGORY-2-" + UUID.randomUUID(),
                "200000.00",
                ProductStatus.ACTIVE
        );

        mockMvc.perform(get("/products")
                        .param("categoryId", firstCategory.getId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.content[0].category.id")
                        .value(firstCategory.getId()));
    }

    @Test
    void shouldFilterProductsByPriceRange() throws Exception {
        Category category = createCategory();

        createProduct(
                category,
                "Cheap Product",
                "Cheap product",
                "CHEAP-" + UUID.randomUUID(),
                "100000.00",
                ProductStatus.ACTIVE
        );

        createProduct(
                category,
                "Medium Product",
                "Medium product",
                "MEDIUM-" + UUID.randomUUID(),
                "500000.00",
                ProductStatus.ACTIVE
        );

        createProduct(
                category,
                "Expensive Product",
                "Expensive product",
                "EXPENSIVE-" + UUID.randomUUID(),
                "1000000.00",
                ProductStatus.ACTIVE
        );

        mockMvc.perform(get("/products")
                        .param("categoryId", category.getId().toString())
                        .param("minPrice", "200000")
                        .param("maxPrice", "800000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalElements").value(1))
                .andExpect(jsonPath("$.data.content[0].name")
                        .value("Medium Product"));
    }

    @Test
    void shouldReturnProductsWithCustomPaginationAndSorting() throws Exception {
        Category category = createCategory();

        createProduct(
                category,
                "Zebra Product",
                "Product Z",
                "ZEBRA-" + UUID.randomUUID(),
                "300000.00",
                ProductStatus.ACTIVE
        );

        createProduct(
                category,
                "Apple Product",
                "Product A",
                "APPLE-" + UUID.randomUUID(),
                "100000.00",
                ProductStatus.ACTIVE
        );

        createProduct(
                category,
                "Mouse Product",
                "Product M",
                "MOUSE-" + UUID.randomUUID(),
                "200000.00",
                ProductStatus.ACTIVE
        );

        mockMvc.perform(get("/products")
                        .param("categoryId", category.getId().toString())
                        .param("page", "0")
                        .param("size", "2")
                        .param("sort", "name")
                        .param("direction", "ASC"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.page").value(0))
                .andExpect(jsonPath("$.data.size").value(2))
                .andExpect(jsonPath("$.data.totalElements").value(3))
                .andExpect(jsonPath("$.data.totalPages").value(2))
                .andExpect(jsonPath("$.data.content.length()").value(2))
                .andExpect(jsonPath("$.data.content[0].name").value("Apple Product"))
                .andExpect(jsonPath("$.data.content[1].name").value("Mouse Product"));
    }

    @Test
    void shouldRejectInvalidPaginationParameters() throws Exception {
        mockMvc.perform(get("/products").param("page", "-1"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/products").param("size", "0"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/products").param("size", "51"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectInvalidCategoryAndPriceParameters() throws Exception {
        mockMvc.perform(get("/products").param("categoryId", "0"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/products").param("minPrice", "-1"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/products").param("maxPrice", "-1"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/products")
                        .param("minPrice", "500000")
                        .param("maxPrice", "200000"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectInvalidSortingParameters() throws Exception {
        mockMvc.perform(get("/products").param("sort", "stockQuantity"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/products").param("direction", "INVALID"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnActiveProductDetail() throws Exception {
        Category category = createCategory();

        Product product = createProduct(
                category,
                "Active Product",
                "Active product description",
                "ACTIVE-DETAIL-" + UUID.randomUUID(),
                "500000.00",
                ProductStatus.ACTIVE
        );

        mockMvc.perform(get("/products/{id}", product.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(product.getId()))
                .andExpect(jsonPath("$.data.name").value("Active Product"))
                .andExpect(jsonPath("$.data.sku").value(product.getSku()))
                .andExpect(jsonPath("$.data.status").value("ACTIVE"))
                .andExpect(jsonPath("$.data.category.id").value(category.getId()))
                .andExpect(jsonPath("$.data.createdAt").exists())
                .andExpect(jsonPath("$.data.updatedAt").exists());
    }

    @Test
    void shouldReturnInactiveProductDetail() throws Exception {
        Category category = createCategory();

        Product product = createProduct(
                category,
                "Inactive Product",
                "Inactive product description",
                "INACTIVE-DETAIL-" + UUID.randomUUID(),
                "300000.00",
                ProductStatus.INACTIVE
        );

        mockMvc.perform(get("/products/{id}", product.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(product.getId()))
                .andExpect(jsonPath("$.data.name").value("Inactive Product"))
                .andExpect(jsonPath("$.data.status").value("INACTIVE"));
    }

    @Test
    void shouldReturnNotFoundWhenProductDoesNotExist() throws Exception {
        mockMvc.perform(get("/products/{id}", 999999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void shouldRejectInvalidProductId() throws Exception {
        mockMvc.perform(get("/products/{id}", 0))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }

    private Category createCategory() {
        return categoryRepository.saveAndFlush(
                new Category(
                        "Product Test Category " + UUID.randomUUID(),
                        "Product controller integration test",
                        CategoryStatus.ACTIVE
                )
        );
    }

    private Product createProduct(
            Category category,
            String name,
            String description,
            String sku,
            String price,
            ProductStatus status
    ) {
        return productRepository.saveAndFlush(
                new Product(
                        sku,
                        name,
                        description,
                        new BigDecimal(price),
                        10,
                        null,
                        category,
                        status
                )
        );
    }
}

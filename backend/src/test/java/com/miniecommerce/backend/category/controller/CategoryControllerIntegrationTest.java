package com.miniecommerce.backend.category.controller;

import com.miniecommerce.backend.category.entity.Category;
import com.miniecommerce.backend.category.entity.CategoryStatus;
import com.miniecommerce.backend.category.repository.CategoryRepository;
import com.miniecommerce.backend.user.entity.User;
import com.miniecommerce.backend.user.entity.UserRole;
import com.miniecommerce.backend.user.repository.UserRepository;
import com.miniecommerce.backend.auth.service.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class CategoryControllerIntegrationTest {

    private static final String PUBLIC_CATEGORY_URL = "/api/categories";
    private static final String ADMIN_CATEGORY_URL = "/api/admin/categories";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtService jwtService;

    @Test
    void shouldReturnActiveCategoriesForGuest() throws Exception {
        String uniqueSuffix = UUID.randomUUID().toString();

        Category activeCategory = createCategory(
                "Active Category " + uniqueSuffix,
                "Active description",
                CategoryStatus.ACTIVE
        );

        Category inactiveCategory = createCategory(
                "Inactive Category " + uniqueSuffix,
                "Inactive description",
                CategoryStatus.INACTIVE
        );

        mockMvc.perform(get(PUBLIC_CATEGORY_URL)
                        .contextPath("/api"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath(
                        "$.data[?(@.id == " + activeCategory.getId() + ")]"
                ).isNotEmpty())
                .andExpect(jsonPath(
                        "$.data[?(@.id == " + inactiveCategory.getId() + ")]"
                ).isEmpty());
    }

    @Test
    void shouldReturnActiveCategoryByIdForGuest() throws Exception {
        Category category = createCategory(
                "Active Category",
                "Active description",
                CategoryStatus.ACTIVE
        );

        mockMvc.perform(get(PUBLIC_CATEGORY_URL + "/{id}", category.getId())
                .contextPath("/api"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(category.getId()))
                .andExpect(jsonPath("$.data.name").value("Active Category"))
                .andExpect(jsonPath("$.data.status").value("ACTIVE"));
    }

    @Test
    void shouldReturn404WhenGuestRequestsInactiveCategory() throws Exception {
        Category category = createCategory(
                "Inactive Category",
                "Inactive description",
                CategoryStatus.INACTIVE
        );

        mockMvc.perform(get(PUBLIC_CATEGORY_URL + "/{id}", category.getId())
                .contextPath("/api"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void shouldReturn403WhenCustomerRequestsAdminCategories() throws Exception {
        String token = createToken(UserRole.CUSTOMER);

        mockMvc.perform(get(ADMIN_CATEGORY_URL)
                        .contextPath("/api")
                        .header("Authorization", "Bearer " + token))
                        .andExpect(status().isForbidden());
    }

    @Test
    void shouldCreateCategoryForAdmin() throws Exception {
        String token = createToken(UserRole.ADMIN);

        String requestBody = """
                {
                    "name": "New Category",
                    "description": "New description",
                    "status": "ACTIVE"
                }
                """;

        mockMvc.perform(post(ADMIN_CATEGORY_URL)
                        .contextPath("/api")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.name").value("New Category"))
                .andExpect(jsonPath("$.data.description").value("New description"))
                .andExpect(jsonPath("$.data.status").value("ACTIVE"));

        org.junit.jupiter.api.Assertions.assertTrue(
                categoryRepository.existsByName("New Category")
        );
    }

    @Test
    void shouldUpdateCategoryForAdmin() throws Exception {
        String token = createToken(UserRole.ADMIN);

        Category category = createCategory(
                "Old Category",
                "Old description",
                CategoryStatus.ACTIVE
        );

        String requestBody = """
                {
                    "name": "Updated Category",
                    "description": "Updated description",
                    "status": "INACTIVE"
                }
                """;

        mockMvc.perform(put(ADMIN_CATEGORY_URL + "/{id}", category.getId())
                        .contextPath("/api")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.name").value("Updated Category"))
                .andExpect(jsonPath("$.data.description").value("Updated description"))
                .andExpect(jsonPath("$.data.status").value("INACTIVE"));

        Category updatedCategory = categoryRepository.findById(category.getId())
                .orElseThrow();

        org.junit.jupiter.api.Assertions.assertEquals(
                "Updated Category",
                updatedCategory.getName()
        );
        org.junit.jupiter.api.Assertions.assertEquals(
                CategoryStatus.INACTIVE,
                updatedCategory.getStatus()
        );
    }

    @Test
    void shouldDeleteCategoryForAdmin() throws Exception {
        String token = createToken(UserRole.ADMIN);

        Category category = createCategory(
                "Category To Delete",
                "Description",
                CategoryStatus.ACTIVE
        );

        mockMvc.perform(delete(ADMIN_CATEGORY_URL + "/{id}", category.getId())
                        .contextPath("/api")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());

        org.junit.jupiter.api.Assertions.assertFalse(
                categoryRepository.existsById(category.getId())
        );
    }

    @Test
    void shouldReturn400WhenAdminSubmitsInvalidCategoryRequest() throws Exception {
        String token = createToken(UserRole.ADMIN);

        String requestBody = """
                {
                    "name": "",
                    "description": "Invalid category"
                }
                """;

        mockMvc.perform(post(ADMIN_CATEGORY_URL)
                        .contextPath("/api")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }

    private Category createCategory(
            String name,
            String description,
            CategoryStatus status
    ) {
        return categoryRepository.saveAndFlush(
                new Category(name, description, status)
        );
    }

    private String createToken(UserRole role) {
        String email = "category-test-" + UUID.randomUUID() + "@example.com";

        User user = userRepository.saveAndFlush(
                new User(email, "test-password-hash", role)
        );

        return jwtService.generateToken(user);
    }
}

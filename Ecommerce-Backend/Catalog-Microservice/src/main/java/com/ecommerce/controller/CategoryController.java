package com.ecommerce.controller;

import com.ecommerce.dto.request.CategoryRequest;
import com.ecommerce.dto.response.CategoryResponse;
import com.ecommerce.service.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/categories")
@RequiredArgsConstructor
@Slf4j
public class CategoryController {

    private final CategoryService categoryService;

    @PreAuthorize("hasAnyRole('ADMIN', 'SELLER')")
    @PostMapping
    public CategoryResponse createCategory(
            @Valid @RequestBody CategoryRequest request) {

        log.info("Received request to create category");

        return categoryService.createCategory(request);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'SELLER')")
    @PutMapping("/{categoryId}")
    public CategoryResponse updateCategory(
            @PathVariable Long categoryId,
            @Valid @RequestBody CategoryRequest request) {

        log.info("Update Category API called with id: {}", categoryId);

        return categoryService.updateCategory(categoryId, request);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{categoryId}")
    public void deleteCategory(@PathVariable Long categoryId) {

        log.info("Delete Category API called for id: {}", categoryId);

        categoryService.deleteCategory(categoryId);
    }

    @GetMapping("/{categoryId}")
    public CategoryResponse getCategoryById(
            @PathVariable Long categoryId) {

        log.info("Get Category API called for id: {}", categoryId);

        return categoryService.getCategoryById(categoryId);
    }

    @GetMapping
    public List<CategoryResponse> getAllCategories() {

        log.info("Get All Categories API called");

        return categoryService.getAllCategories();
    }

    @GetMapping("/root")
    public List<CategoryResponse> getRootCategories() {

        log.info("Get Root Categories API called");

        return categoryService.getRootCategories();
    }

    @GetMapping("/{parentCategoryId}/children")
    public List<CategoryResponse> getChildCategories(
            @PathVariable Long parentCategoryId) {

        log.info(
                "Get Child Categories API called for parent id: {}",
                parentCategoryId
        );

        return categoryService.getChildCategories(parentCategoryId);
    }
}

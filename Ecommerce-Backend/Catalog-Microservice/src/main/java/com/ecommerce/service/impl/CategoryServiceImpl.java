package com.ecommerce.service.impl;

import com.ecommerce.dto.request.CategoryRequest;
import com.ecommerce.dto.response.CategoryResponse;
import com.ecommerce.exception.BadRequestException;
import com.ecommerce.mapper.CategoryMapper;
import com.ecommerce.model.Category;
import com.ecommerce.repository.CategoryRepository;
import com.ecommerce.security.UserContext;
import com.ecommerce.service.CategoryService;
import com.ecommerce.service.factory.CategoryFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final CategoryFactory categoryFactory;
    private final CategoryMapper categoryMapper;

    @Override
    public CategoryResponse createCategory(CategoryRequest request) {

        log.info("Creating category with name: {}", request.getName());

        Category category = categoryFactory.createCategory(request);

        Long currentUserId = UserContext.getCurrentUserId();

        category.setCreatedBy(currentUserId);
        category.setUpdatedBy(currentUserId);

        Category savedCategory = categoryRepository.save(category);

        return categoryMapper.toResponse(savedCategory);
    }

    @Override
    public CategoryResponse updateCategory(Long categoryId, CategoryRequest request) {

        log.info("Updating category with id: {}", categoryId);

        Category category = categoryFactory.getCategoryById(categoryId);

        categoryFactory.validateCategoryNameForUpdate(
                categoryId,
                request.getName()
        );

        // Validate parent category when a new parent ID is provided.
        if (request.getParentCategoryId() != null) {

            validateParentCategory(
                    categoryId,
                    request.getParentCategoryId()
            );

            category.setParentCategoryId(request.getParentCategoryId());
        }

        categoryMapper.updateFromRequest(request, category);

        category.setUpdatedBy(UserContext.getCurrentUserId());

        Category updatedCategory = categoryRepository.save(category);

        return categoryMapper.toResponse(updatedCategory);
    }

    @Override
    public void deleteCategory(Long categoryId) {

        log.info("Deleting category with id: {}", categoryId);

        Category category = categoryFactory.getCategoryById(categoryId);

        // Prevent repeated deactivation.
        if (!Boolean.TRUE.equals(category.getActive())) {
            throw new BadRequestException("Category is already inactive.");
        }

        // A category cannot be deactivated while child categories exist.
        if (categoryRepository.existsByParentCategoryId(categoryId)) {
            throw new BadRequestException(
                    "Cannot deactivate category because child categories exist."
            );
        }

        // Soft delete.
        category.setActive(false);
        category.setUpdatedBy(UserContext.getCurrentUserId());

        categoryRepository.save(category);
    }

    @Override
    public CategoryResponse getCategoryById(Long categoryId) {

        log.info("Fetching category with id: {}", categoryId);

        Category category = categoryFactory.getCategoryById(categoryId);

        return categoryMapper.toResponse(category);
    }

    @Override
    public List<CategoryResponse> getAllCategories() {

        log.info("Fetching all categories");

        return categoryRepository.findAll()
                .stream()
                .map(categoryMapper::toResponse)
                .toList();
    }

    @Override
    public List<CategoryResponse> getRootCategories() {

        log.info("Fetching root categories");

        return categoryRepository.findByParentCategoryIdIsNullAndActiveTrue()
                .stream()
                .map(categoryMapper::toResponse)
                .toList();
    }

    @Override
    public List<CategoryResponse> getChildCategories(Long parentCategoryId) {

        log.info(
                "Fetching child categories for parent category id: {}",
                parentCategoryId
        );

        // Verify that the parent category exists.
        categoryFactory.getCategoryById(parentCategoryId);

        return categoryRepository
                .findByParentCategoryIdAndActiveTrue(parentCategoryId)
                .stream()
                .map(categoryMapper::toResponse)
                .toList();
    }

    private void validateParentCategory(
            Long categoryId,
            Long parentCategoryId
    ) {

        // A category cannot be its own parent.
        if (categoryId.equals(parentCategoryId)) {
            throw new BadRequestException(
                    "A category cannot be its own parent."
            );
        }

        Category parentCategory =
                categoryFactory.getCategoryById(parentCategoryId);

        // Parent category must be active.
        if (!Boolean.TRUE.equals(parentCategory.getActive())) {
            throw new BadRequestException(
                    "Cannot assign an inactive category as parent."
            );
        }

        validateCircularHierarchy(categoryId, parentCategoryId);
    }

    private void validateCircularHierarchy(
            Long categoryId,
            Long parentCategoryId
    ) {

        Set<Long> visitedCategoryIds = new HashSet<>();

        Long currentCategoryId = parentCategoryId;

        while (currentCategoryId != null) {

            // Prevent circular hierarchy involving the category being updated.
            if (currentCategoryId.equals(categoryId)) {
                throw new BadRequestException(
                        "Circular category hierarchy is not allowed."
                );
            }

            // Prevent traversal through an already existing cycle.
            if (!visitedCategoryIds.add(currentCategoryId)) {
                throw new BadRequestException(
                        "Existing circular category hierarchy detected."
                );
            }

            Category currentCategory =
                    categoryFactory.getCategoryById(currentCategoryId);

            currentCategoryId = currentCategory.getParentCategoryId();
        }
    }
}
package com.ecommerce.service.factory;

import com.ecommerce.dto.request.CategoryRequest;
import com.ecommerce.exception.ResourceAlreadyExistsException;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.exception.BadRequestException;
import com.ecommerce.model.Category;
import com.ecommerce.repository.CategoryRepository;
import com.ecommerce.service.MongoSequenceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class CategoryFactory {

    private final CategoryRepository categoryRepository;
    private final MongoSequenceService mongoSequenceService;

    public Category createCategory(CategoryRequest request) {

        log.debug("Creating Category Entity.");

        // Check duplicate category name
        if (categoryRepository.existsByNameIgnoreCase(request.getName())) {
            throw new ResourceAlreadyExistsException(
                    "Category",
                    "name",
                    request.getName()
            );
        }

        Long parentCategoryId = request.getParentCategoryId();

        // Validate parent category
        if (parentCategoryId != null) {

            Category parentCategory = getCategoryById(parentCategoryId);

            if (!Boolean.TRUE.equals(parentCategory.getActive())) {
                throw new BadRequestException(
                        "Cannot create category under an inactive parent category."
                );
            }
        }

        // Generate unique category ID
        Long categoryId =
                mongoSequenceService.getNextSequence("categories");

        return Category.builder()
                .categoryId(categoryId)
                .name(request.getName())
                .description(request.getDescription())
                .parentCategoryId(parentCategoryId)
                .imageUrl(request.getImageUrl())
                .active(
                        request.getActive() != null
                                ? request.getActive()
                                : true
                )
                .build();
    }

    public Category getCategoryById(Long categoryId) {

        log.debug("Fetching category with id: {}", categoryId);

        return categoryRepository.findById(categoryId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Category",
                                "categoryId",
                                categoryId
                        )
                );
    }

    public void validateCategoryNameForUpdate(
            Long categoryId,
            String name) {

        log.debug(
                "Validating category name for update. Category id: {}",
                categoryId
        );

        categoryRepository.findByNameIgnoreCase(name)
                .ifPresent(category -> {

                    if (!category.getCategoryId().equals(categoryId)) {
                        throw new ResourceAlreadyExistsException(
                                "Category",
                                "name",
                                name
                        );
                    }
                });
    }
}

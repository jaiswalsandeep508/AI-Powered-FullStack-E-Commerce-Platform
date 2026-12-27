package com.ecommerce.mapper;

import com.ecommerce.dto.request.CategoryRequest;
import com.ecommerce.dto.response.CategoryResponse;
import com.ecommerce.model.Category;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CategoryMapper {

    private final ModelMapper modelMapper;

    // Convert request DTO to Category entity
    public Category toEntity(CategoryRequest request) {
        return modelMapper.map(request, Category.class);
    }

    // Convert Category entity to response DTO
    public CategoryResponse toResponse(Category category) {
        return modelMapper.map(category, CategoryResponse.class);
    }

    // Update existing Category entity
    public void updateFromRequest(
            CategoryRequest request,
            Category category) {

        modelMapper.map(request, category);
    }
}
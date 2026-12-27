package com.ecommerce.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.*;

import org.hibernate.validator.constraints.URL;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategoryRequest {

    @NotBlank(message = "Category name is required")
    @Size(min = 3, max = 100,
            message = "Category name must be between 3 and 100 characters")
    private String name;

    @Size(max = 500,
            message = "Description cannot exceed 500 characters")
    private String description;

    @Positive(message = "Parent category ID must be positive")
    private Long parentCategoryId;

    @Size(max = 500,
            message = "Image URL cannot exceed 500 characters")
    @URL(message = "Please provide a valid image URL")
    private String imageUrl;

    private Boolean active;
}
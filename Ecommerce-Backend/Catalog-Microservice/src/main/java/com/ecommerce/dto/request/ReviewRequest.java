package com.ecommerce.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReviewRequest {

    @NotNull(message = "Product ID is required.")
    @Positive(message = "Product ID must be greater than 0.")
    private Long productId;

    @NotNull(message = "Rating is required.")
    @Min(value = 1, message = "Rating must be at least 1.")
    @Max(value = 5, message = "Rating cannot exceed 5.")
    private Integer rating;

    @Size(
            max = 100,
            message = "Review title cannot exceed 100 characters."
    )
    private String title;

    @NotBlank(message = "Review comment is required.")
    @Size(
            min = 10,
            max = 2000,
            message = "Review comment must be between 10 and 2000 characters."
    )
    private String comment;
}
package com.ecommerce.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReviewRequest {

    @NotNull(message = "Rating is required.")
    @Min(value = 1, message = "Rating must be at least 1.")
    @Max(value = 5, message = "Rating cannot exceed 5.")
    private Integer rating;

    @Size(max = 150, message = "Review title cannot exceed 150 characters.")
    private String title;

    @NotBlank(message = "Review comment is required.")
    @Size(
            min = 10,
            max = 2000,
            message = "Review comment must be between 10 and 2000 characters."
    )
    private String comment;
}
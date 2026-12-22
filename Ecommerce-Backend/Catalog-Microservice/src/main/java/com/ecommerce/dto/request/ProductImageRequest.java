package com.ecommerce.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductImageRequest {

    @NotNull(message = "Product ID is required.")
    @Positive(message = "Product ID must be greater than 0.")
    private Long productId;

    @NotBlank(message = "Image URL is required.")
    @Size(
            max = 1000,
            message = "Image URL cannot exceed 1000 characters."
    )
    private String imageUrl;

    @NotNull(message = "Display order is required.")
    @PositiveOrZero(message = "Display order cannot be negative.")
    private Integer displayOrder;

    private Boolean primaryImage;
}
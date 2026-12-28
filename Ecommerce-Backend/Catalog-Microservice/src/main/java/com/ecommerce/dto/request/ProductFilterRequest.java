package com.ecommerce.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Positive;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductFilterRequest {

    private String keyword;

    @Positive(message = "Category ID must be positive")
    private Long categoryId;

    @Positive(message = "Brand ID must be positive")
    private Long brandId;

    @DecimalMin(value = "0.00", message = "Minimum price cannot be negative")
    private BigDecimal minPrice;

    @DecimalMin(value = "0.00", message = "Maximum price cannot be negative")
    private BigDecimal maxPrice;

    @DecimalMin(value = "1.00", message = "Minimum rating must be at least 1")
    @DecimalMax(value = "5.00", message = "Minimum rating cannot exceed 5")
    private Double minimumRating;

    private Boolean active;
}
package com.ecommerce.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductRequest {

    @NotBlank(message = "Product name is required.")
    @Size(
            min = 3,
            max = 150,
            message = "Product name must be between 3 and 150 characters."
    )
    private String name;

    @Size(
            max = 2000,
            message = "Description cannot exceed 2000 characters."
    )
    private String description;

    @NotBlank(message = "SKU is required.")
    @Size(
            min = 3,
            max = 50,
            message = "SKU must be between 3 and 50 characters."
    )
    private String sku;

    @NotNull(message = "Product price is required.")
    @DecimalMin(
            value = "0.01",
            message = "Price must be greater than 0."
    )
    private BigDecimal price;

    @DecimalMin(
            value = "0.0",
            message = "Discount cannot be negative."
    )
    private BigDecimal discount;

    @DecimalMin(
            value = "0.0",
            message = "Special price cannot be negative."
    )
    private BigDecimal specialPrice;

    @NotNull(message = "Category ID is required.")
    @Positive(message = "Category ID must be greater than 0.")
    private Long categoryId;

    @NotNull(message = "Brand ID is required.")
    @Positive(message = "Brand ID must be greater than 0.")
    private Long brandId;

    private Boolean active;
}
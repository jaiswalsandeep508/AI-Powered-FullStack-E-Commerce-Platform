package com.ecommerce.dto.response;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductImageResponse {

    private Long productImageId;

    private Long productId;

    private String imageUrl;

    private Integer displayOrder;

    private Boolean primaryImage;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
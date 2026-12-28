package com.ecommerce.service.factory;

import com.ecommerce.dto.request.ProductImageRequest;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.mapper.ProductImageMapper;
import com.ecommerce.model.ProductImage;
import com.ecommerce.repository.ProductImageRepository;
import com.ecommerce.service.MongoSequenceService;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ProductImageFactory {

    private final ProductImageRepository productImageRepository;
    private final ProductImageMapper productImageMapper;
    private final MongoSequenceService mongoSequenceService;

    public ProductImage create(Long productId, ProductImageRequest request) {

        ProductImage productImage = productImageMapper.toEntity(request);

        productImage.setProductImageId(
                mongoSequenceService.getNextSequence("product_images")
        );

        productImage.setProductId(productId);

        return productImage;
    }

    public ProductImage getProductImageById(Long productImageId) {

        return productImageRepository.findById(productImageId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "ProductImage",
                                "id",
                                productImageId
                        )
                );
    }
}
package com.ecommerce.service;

import com.ecommerce.dto.request.ProductFilterRequest;
import com.ecommerce.dto.request.ProductImageRequest;
import com.ecommerce.dto.request.ProductRequest;
import com.ecommerce.dto.response.PageResponse;
import com.ecommerce.dto.response.ProductImageResponse;
import com.ecommerce.dto.response.ProductResponse;

public interface ProductService {

    ProductResponse createProduct(ProductRequest request);

    ProductResponse updateProduct(Long productId, ProductRequest request);

    void deleteProduct(Long productId);

    ProductResponse getProductById(Long productId);

    PageResponse<ProductResponse> getAllProducts(
            Integer page,
            Integer size,
            String sortBy,
            String direction
    );

    PageResponse<ProductResponse> searchProducts(
            String keyword,
            Integer page,
            Integer size,
            String sortBy,
            String direction
    );

    PageResponse<ProductResponse> filterProducts(
            ProductFilterRequest filterRequest,
            Integer page,
            Integer size,
            String sortBy,
            String direction
    );

    ProductImageResponse uploadProductImage(
            Long productId,
            ProductImageRequest request
    );

    void deleteProductImage(
            Long productId,
            Long productImageId
    );
}
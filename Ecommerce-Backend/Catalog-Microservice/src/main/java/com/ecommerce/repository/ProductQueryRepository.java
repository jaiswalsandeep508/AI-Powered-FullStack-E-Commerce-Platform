package com.ecommerce.repository;

import com.ecommerce.dto.request.ProductFilterRequest;
import com.ecommerce.model.Product;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ProductQueryRepository {

    /**
     * Searches and filters products using the provided criteria.
     *
     * ADMIN:
     * Can view all products.
     *
     * SELLER:
     * Can view only their own products.
     *
     * CUSTOMER / PUBLIC:
     * Can view only active products.
     */
    Page<Product> searchProducts(
            ProductFilterRequest filterRequest,
            Long currentUserId,
            boolean admin,
            boolean seller,
            Pageable pageable
    );
}
package com.ecommerce.repository;

import com.ecommerce.model.Product;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProductRepository
        extends MongoRepository<Product, Long>, ProductQueryRepository {

    boolean existsBySkuIgnoreCase(String sku);

    boolean existsBySkuIgnoreCaseAndProductIdNot(String sku, Long productId);

    Optional<Product> findBySkuIgnoreCase(String sku);

    boolean existsByBrandIdAndActiveTrue(Long brandId);

    boolean existsByCategoryIdAndActiveTrue(Long categoryId);
}
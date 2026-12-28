package com.ecommerce.repository;

import com.ecommerce.model.ProductImage;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductImageRepository extends MongoRepository<ProductImage, Long> {

    List<ProductImage> findByProductIdOrderByDisplayOrderAsc(Long productId);

    boolean existsByProductId(Long productId);

    // Fetch images of multiple products in a single database query.
    List<ProductImage> findByProductIdInOrderByDisplayOrderAsc(
            List<Long> productIds
    );
}
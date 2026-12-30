package com.ecommerce.service.factory;

import com.ecommerce.dto.request.ReviewRequest;
import com.ecommerce.exception.ResourceAlreadyExistsException;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.mapper.ReviewMapper;
import com.ecommerce.model.Product;
import com.ecommerce.model.Review;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.repository.ReviewRepository;
import com.ecommerce.service.MongoSequenceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class ReviewFactory {

    private final ReviewRepository reviewRepository;

    private final ProductRepository productRepository;

    private final ReviewMapper reviewMapper;

    private final MongoSequenceService mongoSequenceService;

    public Review create(
            ReviewRequest request,
            Long productId,
            Long userId
    ) {

        log.debug(
                "Creating review for product ID: {} and user ID: {}",
                productId,
                userId
        );

        Review review = reviewMapper.toEntity(request);

        Long reviewId =
                mongoSequenceService.getNextSequence("reviews");

        review.setReviewId(reviewId);
        review.setProductId(productId);
        review.setUserId(userId);

        return review;
    }

    public Product getProduct(Long productId) {

        log.debug("Fetching product with ID: {}", productId);

        return productRepository.findById(productId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Product",
                                "id",
                                productId
                        ));
    }

    public Review getReview(Long reviewId) {

        log.debug("Fetching review with ID: {}", reviewId);

        return reviewRepository.findById(reviewId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Review",
                                "id",
                                reviewId
                        ));
    }

    public void validateDuplicateReview(
            Long productId,
            Long userId
    ) {

        log.debug(
                "Checking duplicate review for product ID: {} and user ID: {}",
                productId,
                userId
        );

        if (reviewRepository.existsByProductIdAndUserId(
                productId,
                userId
        )) {

            throw new ResourceAlreadyExistsException(
                    "Review",
                    "userId",
                    userId
            );
        }
    }
}
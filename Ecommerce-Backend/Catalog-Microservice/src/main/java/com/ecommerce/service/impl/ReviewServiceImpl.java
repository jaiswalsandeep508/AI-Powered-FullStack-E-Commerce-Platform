package com.ecommerce.service.impl;

import com.ecommerce.dto.request.ReviewRequest;
import com.ecommerce.dto.response.PageResponse;
import com.ecommerce.dto.response.ReviewResponse;
import com.ecommerce.exception.BusinessRuleViolationException;
import com.ecommerce.exception.ResourceAlreadyExistsException;
import com.ecommerce.mapper.ReviewMapper;
import com.ecommerce.model.Product;
import com.ecommerce.model.Review;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.repository.ReviewRepository;
import com.ecommerce.security.UserContext;
import com.ecommerce.service.ReviewService;
import com.ecommerce.service.factory.ReviewFactory;
import com.ecommerce.util.PageRequestUtil;
import com.ecommerce.util.PageResponseUtil;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;

    private final ProductRepository productRepository;

    private final ReviewFactory reviewFactory;

    private final ReviewMapper reviewMapper;


    // --------------------------------------------------
    // ADD REVIEW
    // --------------------------------------------------

    @Override
    public ReviewResponse addReview(
            Long productId,
            ReviewRequest request) {

        validateCustomer();

        Long userId = UserContext.getCurrentUserId();

        Product product = reviewFactory.getProduct(productId);

        validateActiveProduct(product);

        reviewFactory.validateDuplicateReview(productId, userId);

        Review review = reviewFactory.create(
                request,
                productId,
                userId
        );

        Review savedReview;

        try {

            savedReview = reviewRepository.save(review);

        } catch (DuplicateKeyException exception) {

            throw new ResourceAlreadyExistsException(
                    "Review",
                    "userId",
                    userId
            );
        }

        updateProductRating(product);

        log.info(
                "Review created successfully. Review ID: {}, Product ID: {}",
                savedReview.getReviewId(),
                productId
        );

        return reviewMapper.toResponse(savedReview);
    }


    // --------------------------------------------------
    // UPDATE REVIEW
    // --------------------------------------------------

    @Override
    public ReviewResponse updateReview(
            Long reviewId,
            ReviewRequest request) {

        validateCustomer();

        Long userId = UserContext.getCurrentUserId();

        Review review = reviewFactory.getReview(reviewId);

        validateOwnership(review, userId);

        Product product = reviewFactory.getProduct(
                review.getProductId()
        );

        validateActiveProduct(product);

        reviewMapper.updateFromRequest(request, review);

        Review updatedReview = reviewRepository.save(review);

        updateProductRating(product);

        log.info(
                "Review updated successfully. Review ID: {}",
                reviewId
        );

        return reviewMapper.toResponse(updatedReview);
    }


    // --------------------------------------------------
    // DELETE REVIEW
    // --------------------------------------------------

    @Override
    public void deleteReview(Long reviewId) {

        Review review = reviewFactory.getReview(reviewId);

        Long userId = UserContext.getCurrentUserId();

        validateDeletePermission(review, userId);

        Product product = reviewFactory.getProduct(
                review.getProductId()
        );

        reviewRepository.delete(review);

        updateProductRating(product);

        log.info(
                "Review deleted successfully. Review ID: {}",
                reviewId
        );
    }


    // --------------------------------------------------
    // GET PRODUCT REVIEWS
    // --------------------------------------------------

    @Override
    public PageResponse<ReviewResponse> getProductReviews(
            Long productId,
            int page,
            int size) {

        Product product = reviewFactory.getProduct(productId);

        validateActiveProduct(product);

        Pageable pageable = PageRequestUtil.createPageRequest(
                page,
                size,
                "createdAt",
                "DESC"
        );

        Page<Review> reviews =
                reviewRepository.findByProductId(
                        productId,
                        pageable
                );

        Page<ReviewResponse> responsePage =
                reviews.map(reviewMapper::toResponse);

        return PageResponseUtil.from(responsePage);
    }


    // --------------------------------------------------
    // PRODUCT RATING CALCULATION
    // --------------------------------------------------

    private void updateProductRating(Product product) {

        List<Review> reviews =
                reviewRepository.findByProductId(
                        product.getProductId()
                );

        int reviewCount = reviews.size();

        product.setReviewCount(reviewCount);

        if (reviewCount == 0) {

            product.setAverageRating(null);

        } else {

            double averageRating = reviews.stream()
                    .mapToInt(Review::getRating)
                    .average()
                    .orElseThrow();

            double roundedAverage = BigDecimal.valueOf(averageRating)
                    .setScale(2, RoundingMode.HALF_UP)
                    .doubleValue();

            product.setAverageRating(roundedAverage);
        }

        productRepository.save(product);

        log.info(
                "Product rating updated. Product ID: {}, Average Rating: {}, Review Count: {}",
                product.getProductId(),
                product.getAverageRating(),
                reviewCount
        );
    }


    // --------------------------------------------------
    // OWNERSHIP VALIDATION
    // --------------------------------------------------

    private void validateOwnership(
            Review review,
            Long userId) {

        if (!Objects.equals(review.getUserId(), userId)) {

            throw new AccessDeniedException(
                    "You are not authorized to modify this review."
            );
        }
    }


    // --------------------------------------------------
    // DELETE PERMISSION
    // --------------------------------------------------

    private void validateDeletePermission(
            Review review,
            Long userId) {

        if (isAdmin()) {
            return;
        }

        validateCustomer();

        validateOwnership(review, userId);
    }


    // --------------------------------------------------
    // PRODUCT VALIDATION
    // --------------------------------------------------

    private void validateActiveProduct(Product product) {

        if (!Boolean.TRUE.equals(product.getActive())) {

            throw new BusinessRuleViolationException(
                    "Reviews are not available for inactive products."
            );
        }
    }


    // --------------------------------------------------
    // ROLE VALIDATIONS
    // --------------------------------------------------

    private void validateCustomer() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        boolean isCustomer = authentication != null
                && authentication.isAuthenticated()
                && authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_CUSTOMER")
                );

        if (!isCustomer) {

            throw new AccessDeniedException(
                    "Only customers can perform this operation."
            );
        }
    }


    private boolean isAdmin() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()) {

            return false;
        }

        return authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN")
                );
    }
}
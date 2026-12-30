package com.ecommerce.service;

import com.ecommerce.dto.request.ReviewRequest;
import com.ecommerce.dto.response.PageResponse;
import com.ecommerce.dto.response.ReviewResponse;

public interface ReviewService {

    ReviewResponse addReview(Long productId, ReviewRequest request);

    ReviewResponse updateReview(Long reviewId, ReviewRequest request);

    void deleteReview(Long reviewId);

    PageResponse<ReviewResponse> getProductReviews(
            Long productId,
            int page,
            int size
    );
}
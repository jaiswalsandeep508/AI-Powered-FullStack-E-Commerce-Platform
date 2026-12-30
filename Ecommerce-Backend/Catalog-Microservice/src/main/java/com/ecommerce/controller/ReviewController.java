package com.ecommerce.controller;

import com.ecommerce.dto.request.ReviewRequest;
import com.ecommerce.dto.response.PageResponse;
import com.ecommerce.dto.response.ReviewResponse;
import com.ecommerce.service.ReviewService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;


    // --------------------------------------------------
    // ADD REVIEW
    // --------------------------------------------------

    @PostMapping("/products/{productId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ReviewResponse> addReview(

            @PathVariable Long productId,

            @Valid @RequestBody ReviewRequest request) {

        ReviewResponse response =
                reviewService.addReview(productId, request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }


    // --------------------------------------------------
    // UPDATE REVIEW
    // --------------------------------------------------

    @PutMapping("/{reviewId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ReviewResponse> updateReview(

            @PathVariable Long reviewId,

            @Valid @RequestBody ReviewRequest request) {

        ReviewResponse response =
                reviewService.updateReview(reviewId, request);

        return ResponseEntity.ok(response);
    }


    // --------------------------------------------------
    // DELETE REVIEW
    // --------------------------------------------------

    @DeleteMapping("/{reviewId}")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public ResponseEntity<Void> deleteReview(

            @PathVariable Long reviewId) {

        reviewService.deleteReview(reviewId);

        return ResponseEntity.noContent().build();
    }


    // --------------------------------------------------
    // GET PRODUCT REVIEWS - PAGINATION
    // --------------------------------------------------

    @GetMapping("/products/{productId}")
    public ResponseEntity<PageResponse<ReviewResponse>> getProductReviews(

            @PathVariable Long productId,

            @RequestParam(defaultValue = "0") int page,

            @RequestParam(defaultValue = "10") int size) {

        PageResponse<ReviewResponse> response =
                reviewService.getProductReviews(
                        productId,
                        page,
                        size
                );

        return ResponseEntity.ok(response);
    }
}
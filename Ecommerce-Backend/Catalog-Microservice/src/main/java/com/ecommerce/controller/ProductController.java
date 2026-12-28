package com.ecommerce.controller;

import com.ecommerce.dto.request.ProductFilterRequest;
import com.ecommerce.dto.request.ProductImageRequest;
import com.ecommerce.dto.request.ProductRequest;

import com.ecommerce.dto.response.PageResponse;
import com.ecommerce.dto.response.ProductImageResponse;
import com.ecommerce.dto.response.ProductResponse;

import com.ecommerce.service.ProductService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;


    // --------------------------------------------------
    // CREATE PRODUCT
    // --------------------------------------------------

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'SELLER')")
    public ResponseEntity<ProductResponse> createProduct(
            @Valid @RequestBody ProductRequest request) {

        ProductResponse response =
                productService.createProduct(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }


    // --------------------------------------------------
    // UPDATE PRODUCT
    // --------------------------------------------------

    @PutMapping("/{productId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SELLER')")
    public ResponseEntity<ProductResponse> updateProduct(
            @PathVariable Long productId,
            @Valid @RequestBody ProductRequest request) {

        ProductResponse response =
                productService.updateProduct(productId, request);

        return ResponseEntity.ok(response);
    }


    // --------------------------------------------------
    // DELETE PRODUCT - SOFT DELETE
    // --------------------------------------------------

    @DeleteMapping("/{productId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SELLER')")
    public ResponseEntity<Void> deleteProduct(
            @PathVariable Long productId) {

        productService.deleteProduct(productId);

        return ResponseEntity.noContent().build();
    }


    // --------------------------------------------------
    // GET PRODUCT BY ID
    // --------------------------------------------------

    @GetMapping("/{productId}")
    public ResponseEntity<ProductResponse> getProductById(
            @PathVariable Long productId) {

        ProductResponse response =
                productService.getProductById(productId);

        return ResponseEntity.ok(response);
    }


    // --------------------------------------------------
    // GET ALL PRODUCTS - PAGINATION + SORTING
    // --------------------------------------------------

    @GetMapping
    public ResponseEntity<PageResponse<ProductResponse>> getAllProducts(

            @RequestParam(defaultValue = "0") Integer page,

            @RequestParam(defaultValue = "10") Integer size,

            @RequestParam(defaultValue = "createdAt") String sortBy,

            @RequestParam(defaultValue = "desc") String direction) {

        PageResponse<ProductResponse> response =
                productService.getAllProducts(
                        page,
                        size,
                        sortBy,
                        direction
                );

        return ResponseEntity.ok(response);
    }


    // --------------------------------------------------
    // SEARCH PRODUCTS
    // --------------------------------------------------

    @GetMapping("/search")
    public ResponseEntity<PageResponse<ProductResponse>> searchProducts(

            @RequestParam String keyword,

            @RequestParam(defaultValue = "0") Integer page,

            @RequestParam(defaultValue = "10") Integer size,

            @RequestParam(defaultValue = "createdAt") String sortBy,

            @RequestParam(defaultValue = "desc") String direction) {

        PageResponse<ProductResponse> response =
                productService.searchProducts(
                        keyword,
                        page,
                        size,
                        sortBy,
                        direction
                );

        return ResponseEntity.ok(response);
    }


    // --------------------------------------------------
    // FILTER PRODUCTS
    // --------------------------------------------------

    @PostMapping("/filter")
    public ResponseEntity<PageResponse<ProductResponse>> filterProducts(

            @Valid @RequestBody ProductFilterRequest filterRequest,

            @RequestParam(defaultValue = "0") Integer page,

            @RequestParam(defaultValue = "10") Integer size,

            @RequestParam(defaultValue = "createdAt") String sortBy,

            @RequestParam(defaultValue = "desc") String direction) {

        PageResponse<ProductResponse> response =
                productService.filterProducts(
                        filterRequest,
                        page,
                        size,
                        sortBy,
                        direction
                );

        return ResponseEntity.ok(response);
    }


    // --------------------------------------------------
    // UPLOAD PRODUCT IMAGE
    // --------------------------------------------------

    @PostMapping("/{productId}/images")
    @PreAuthorize("hasAnyRole('ADMIN', 'SELLER')")
    public ResponseEntity<ProductImageResponse> uploadProductImage(

            @PathVariable Long productId,

            @Valid @RequestBody ProductImageRequest request) {

        ProductImageResponse response =
                productService.uploadProductImage(
                        productId,
                        request
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }


    // --------------------------------------------------
    // DELETE PRODUCT IMAGE
    // --------------------------------------------------

    @DeleteMapping("/{productId}/images/{productImageId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SELLER')")
    public ResponseEntity<Void> deleteProductImage(

            @PathVariable Long productId,

            @PathVariable Long productImageId) {

        productService.deleteProductImage(
                productId,
                productImageId
        );

        return ResponseEntity.noContent().build();
    }
}
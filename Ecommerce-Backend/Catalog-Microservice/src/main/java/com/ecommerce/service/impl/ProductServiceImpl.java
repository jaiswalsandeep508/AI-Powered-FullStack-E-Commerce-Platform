package com.ecommerce.service.impl;

import com.ecommerce.dto.request.ProductFilterRequest;
import com.ecommerce.dto.request.ProductImageRequest;
import com.ecommerce.dto.request.ProductRequest;

import com.ecommerce.dto.response.PageResponse;
import com.ecommerce.dto.response.ProductImageResponse;
import com.ecommerce.dto.response.ProductResponse;

import com.ecommerce.exception.AccessDeniedException;
import com.ecommerce.exception.BadRequestException;
import com.ecommerce.exception.ResourceNotFoundException;

import com.ecommerce.mapper.ProductImageMapper;
import com.ecommerce.mapper.ProductMapper;

import com.ecommerce.model.Product;
import com.ecommerce.model.ProductImage;

import com.ecommerce.repository.ProductImageRepository;
import com.ecommerce.repository.ProductRepository;

import com.ecommerce.security.UserContext;

import com.ecommerce.service.ProductService;

import com.ecommerce.service.factory.ProductFactory;
import com.ecommerce.service.factory.ProductImageFactory;

import com.ecommerce.util.PageRequestUtil;
import com.ecommerce.util.PageResponseUtil;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;

    private final ProductImageRepository productImageRepository;

    private final ProductFactory productFactory;

    private final ProductImageFactory productImageFactory;

    private final ProductMapper productMapper;

    private final ProductImageMapper productImageMapper;


    // --------------------------------------------------
    // CREATE PRODUCT
    // --------------------------------------------------

    @Override
    public ProductResponse createProduct(ProductRequest request) {

        Product product = productFactory.createProduct(request);

        Long currentUserId = UserContext.getCurrentUserId();

        product.setSellerId(currentUserId);

        product.setCreatedBy(currentUserId);

        product.setUpdatedBy(currentUserId);

        calculateSpecialPrice(product);

        Product savedProduct = productRepository.save(product);

        return toProductResponse(savedProduct);
    }


    // --------------------------------------------------
    // UPDATE PRODUCT
    // --------------------------------------------------

    @Override
    public ProductResponse updateProduct(
            Long productId,
            ProductRequest request) {

        Product product = productFactory.getProductById(productId);

        validateProductOwnership(product);

        if (Boolean.FALSE.equals(product.getActive())) {
            throw new BadRequestException(
                    "Cannot update an inactive product."
            );
        }

        productFactory.validateSkuForUpdate(
                productId,
                request.getSku()
        );

        productFactory.validateBrandAndCategory(
                request.getBrandId(),
                request.getCategoryId()
        );

        productMapper.updateFromRequest(request, product);

        calculateSpecialPrice(product);

        product.setUpdatedBy(UserContext.getCurrentUserId());

        Product updatedProduct = productRepository.save(product);

        return toProductResponse(updatedProduct);
    }


    // --------------------------------------------------
    // DELETE PRODUCT - SOFT DELETE
    // --------------------------------------------------

    @Override
    public void deleteProduct(Long productId) {

        Product product = productFactory.getProductById(productId);

        validateProductOwnership(product);

        if (Boolean.FALSE.equals(product.getActive())) {
            throw new BadRequestException(
                    "Product is already inactive."
            );
        }

        product.setActive(false);

        product.setUpdatedBy(UserContext.getCurrentUserId());

        productRepository.save(product);
    }


    // --------------------------------------------------
    // GET PRODUCT BY ID
    // --------------------------------------------------

    @Override
    public ProductResponse getProductById(Long productId) {

        Product product = productFactory.getProductById(productId);

        validateProductVisibility(product);

        return toProductResponse(product);
    }


    // --------------------------------------------------
    // GET ALL PRODUCTS - PAGINATION + SORTING
    // --------------------------------------------------

    @Override
    public PageResponse<ProductResponse> getAllProducts(
            Integer page,
            Integer size,
            String sortBy,
            String direction) {

        Pageable pageable = PageRequestUtil.createPageRequest(
                page,
                size,
                sortBy,
                direction
        );

        ProductFilterRequest filterRequest = ProductFilterRequest.builder()
                .build();

        Page<Product> products = searchProductsInDatabase(
                filterRequest,
                pageable
        );

        return toProductPageResponse(products);
    }


    // --------------------------------------------------
    // SEARCH PRODUCTS
    // --------------------------------------------------

    @Override
    public PageResponse<ProductResponse> searchProducts(
            String keyword,
            Integer page,
            Integer size,
            String sortBy,
            String direction) {

        ProductFilterRequest filterRequest = ProductFilterRequest.builder()
                .keyword(keyword)
                .build();

        return filterProducts(
                filterRequest,
                page,
                size,
                sortBy,
                direction
        );
    }


    // --------------------------------------------------
    // FILTER PRODUCTS
    // --------------------------------------------------

    @Override
    public PageResponse<ProductResponse> filterProducts(
            ProductFilterRequest filterRequest,
            Integer page,
            Integer size,
            String sortBy,
            String direction) {

        validatePriceRange(filterRequest);

        Pageable pageable = PageRequestUtil.createPageRequest(
                page,
                size,
                sortBy,
                direction
        );

        Page<Product> products = searchProductsInDatabase(
                filterRequest,
                pageable
        );

        return toProductPageResponse(products);
    }


    // --------------------------------------------------
    // UPLOAD PRODUCT IMAGE
    // --------------------------------------------------

    @Override
    public ProductImageResponse uploadProductImage(
            Long productId,
            ProductImageRequest request) {

        Product product = productFactory.getProductById(productId);

        validateProductOwnership(product);

        if (Boolean.FALSE.equals(product.getActive())) {
            throw new BadRequestException(
                    "Cannot upload images for an inactive product."
            );
        }

        Long currentUserId = UserContext.getCurrentUserId();

        // If the new image is primary, remove the primary
        // status from existing images.

        if (Boolean.TRUE.equals(request.getPrimaryImage())) {

            List<ProductImage> existingImages =
                    productImageRepository
                            .findByProductIdOrderByDisplayOrderAsc(productId);

            existingImages.forEach(image -> {
                image.setPrimaryImage(false);
                image.setUpdatedBy(currentUserId);
            });

            productImageRepository.saveAll(existingImages);
        }

        ProductImage productImage =
                productImageFactory.create(productId, request);

        productImage.setCreatedBy(currentUserId);

        productImage.setUpdatedBy(currentUserId);

        ProductImage savedImage =
                productImageRepository.save(productImage);

        return productImageMapper.toResponse(savedImage);
    }


    // --------------------------------------------------
    // DELETE PRODUCT IMAGE
    // --------------------------------------------------

    @Override
    public void deleteProductImage(
            Long productId,
            Long productImageId) {

        Product product = productFactory.getProductById(productId);

        validateProductOwnership(product);

        ProductImage productImage =
                productImageFactory.getProductImageById(productImageId);

        // Ensure image belongs to the requested product.

        if (!Objects.equals(
                productImage.getProductId(),
                productId)) {

            throw new ResourceNotFoundException(
                    "Product image",
                    "productId",
                    productId
            );
        }

        productImageRepository.delete(productImage);
    }


    // --------------------------------------------------
    // ROLE-BASED PRODUCT SEARCH
    // --------------------------------------------------

    private Page<Product> searchProductsInDatabase(
            ProductFilterRequest filterRequest,
            Pageable pageable) {

        return productRepository.searchProducts(
                filterRequest,
                UserContext.getCurrentUserIdOrNull(),
                isAdmin(),
                isSeller(),
                pageable
        );
    }


    // --------------------------------------------------
    // PRODUCT RESPONSE MAPPING WITH NESTED IMAGES
    // --------------------------------------------------

    // Used for single-product responses.

    private ProductResponse toProductResponse(Product product) {

        ProductResponse response = productMapper.toResponse(product);

        List<ProductImageResponse> images =
                productImageRepository
                        .findByProductIdOrderByDisplayOrderAsc(
                                product.getProductId()
                        )
                        .stream()
                        .map(productImageMapper::toResponse)
                        .toList();

        response.setImages(images);

        return response;
    }


    // --------------------------------------------------
    // OPTIMIZED PAGINATION - PREVENT N+1 QUERY
    // --------------------------------------------------

    private PageResponse<ProductResponse> toProductPageResponse(
            Page<Product> products) {

        // No products: return an empty page response.
        if (products.isEmpty()) {
            return PageResponseUtil.from(
                    products.map(productMapper::toResponse)
            );
        }

        // Step 1: Collect all product IDs from the current page.

        List<Long> productIds = products.getContent()
                .stream()
                .map(Product::getProductId)
                .toList();

        // Step 2: Fetch images for all products in ONE query.

        List<ProductImage> productImages =
                productImageRepository
                        .findByProductIdInOrderByDisplayOrderAsc(productIds);

        // Step 3: Group images by productId.

        Map<Long, List<ProductImageResponse>> imagesByProductId =
                productImages.stream()
                        .collect(Collectors.groupingBy(
                                ProductImage::getProductId,
                                Collectors.mapping(
                                        productImageMapper::toResponse,
                                        Collectors.toList()
                                )
                        ));

        // Step 4: Map products and attach their images.

        Page<ProductResponse> responsePage = products.map(product -> {

            ProductResponse response = productMapper.toResponse(product);

            response.setImages(
                    imagesByProductId.getOrDefault(
                            product.getProductId(),
                            List.of()
                    )
            );

            return response;
        });

        // Step 5: Convert to custom PageResponse.

        return PageResponseUtil.from(responsePage);
    }


    // --------------------------------------------------
    // VALIDATIONS
    // --------------------------------------------------

    private void validateProductOwnership(Product product) {

        Long currentUserId = UserContext.getCurrentUserId();

        if (!isAdmin()
                && !Objects.equals(product.getSellerId(), currentUserId)) {

            throw new AccessDeniedException(
                    "You are not authorized to perform this operation."
            );
        }
    }


    private void validateProductVisibility(Product product) {

        if (isAdmin()) {
            return;
        }

        if (isSeller()) {
            validateProductOwnership(product);
            return;
        }

        if (!Boolean.TRUE.equals(product.getActive())) {

            throw new ResourceNotFoundException(
                    "Product",
                    "id",
                    product.getProductId()
            );
        }
    }


    private void validatePriceRange(ProductFilterRequest request) {

        if (request.getMinPrice() != null
                && request.getMaxPrice() != null
                && request.getMinPrice().compareTo(request.getMaxPrice()) > 0) {

            throw new BadRequestException(
                    "Minimum price cannot be greater than maximum price."
            );
        }
    }


    // --------------------------------------------------
    // ROLE CHECKS
    // --------------------------------------------------

    private boolean isAdmin() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }

        return authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN")
                );
    }


    private boolean isSeller() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }

        return authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_SELLER")
                );
    }


    // --------------------------------------------------
    // SPECIAL PRICE CALCULATION
    // --------------------------------------------------

    private void calculateSpecialPrice(Product product) {

        BigDecimal price = product.getPrice();

        BigDecimal discount = product.getDiscount() == null
                ? BigDecimal.ZERO
                : product.getDiscount();

        product.setDiscount(discount);

        BigDecimal specialPrice = price
                .multiply(BigDecimal.valueOf(100).subtract(discount))
                .divide(
                        BigDecimal.valueOf(100),
                        2,
                        RoundingMode.HALF_UP
                );

        product.setSpecialPrice(specialPrice);
    }
}
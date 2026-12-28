package com.ecommerce.service.factory;

import com.ecommerce.dto.request.ProductRequest;
import com.ecommerce.mapper.ProductMapper;
import com.ecommerce.model.Brand;
import com.ecommerce.model.Category;
import com.ecommerce.model.Product;
import com.ecommerce.repository.BrandRepository;
import com.ecommerce.repository.CategoryRepository;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.service.MongoSequenceService;
import com.ecommerce.exception.BadRequestException;
import com.ecommerce.exception.ResourceAlreadyExistsException;
import com.ecommerce.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ProductFactory {

    private final ProductRepository productRepository;
    private final BrandRepository brandRepository;
    private final CategoryRepository categoryRepository;
    private final ProductMapper productMapper;
    private final MongoSequenceService mongoSequenceService;

    public Product createProduct(ProductRequest request) {

        validateSku(request.getSku());
        validateBrandAndCategory(
                request.getBrandId(),
                request.getCategoryId()
        );

        Product product = productMapper.toEntity(request);

        product.setProductId(
                mongoSequenceService.getNextSequence("products")
        );

        return product;
    }

    public Product getProductById(Long productId) {

        return productRepository.findById(productId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Product", "id", productId
                        )
                );
    }

    public void validateSku(String sku) {

        if (productRepository.existsBySkuIgnoreCase(sku)) {
            throw new ResourceAlreadyExistsException(
                    "Product", "sku", sku
            );
        }
    }

    public void validateSkuForUpdate(Long productId, String sku) {

        if (productRepository.existsBySkuIgnoreCaseAndProductIdNot(
                sku, productId
        )) {
            throw new ResourceAlreadyExistsException(
                    "Product", "sku", sku
            );
        }
    }

    public void validateBrandAndCategory(
            Long brandId,
            Long categoryId
    ) {

        Brand brand = brandRepository.findById(brandId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Brand", "id", brandId
                        )
                );

        if (!Boolean.TRUE.equals(brand.getActive())) {
            throw new BadRequestException(
                    "Cannot create product with an inactive brand."
            );
        }

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Category", "id", categoryId
                        )
                );

        if (!Boolean.TRUE.equals(category.getActive())) {
            throw new BadRequestException(
                    "Cannot create product with an inactive category."
            );
        }
    }
}
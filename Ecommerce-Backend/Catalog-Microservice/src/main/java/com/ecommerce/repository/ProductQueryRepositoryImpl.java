package com.ecommerce.repository;

import com.ecommerce.dto.request.ProductFilterRequest;
import com.ecommerce.model.Product;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;

import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@Repository
@RequiredArgsConstructor
public class ProductQueryRepositoryImpl implements ProductQueryRepository {

    private final MongoTemplate mongoTemplate;

    @Override
    public Page<Product> searchProducts(
            ProductFilterRequest filterRequest,
            Long currentUserId,
            boolean admin,
            boolean seller,
            Pageable pageable) {

        List<Criteria> criteriaList = new ArrayList<>();

        // 1. Role-based visibility

        if (admin) {

            // ADMIN can view all products.
            // No additional visibility restriction.

        } else if (seller) {

            // SELLER can view only their own products.
            criteriaList.add(
                    Criteria.where("sellerId").is(currentUserId)
            );

        } else {

            // CUSTOMER / PUBLIC can view only active products.
            criteriaList.add(
                    Criteria.where("active").is(true)
            );
        }

        // 2. Keyword search

        if (StringUtils.hasText(filterRequest.getKeyword())) {

            String keyword = Pattern.quote(
                    filterRequest.getKeyword().trim()
            );

            criteriaList.add(
                    Criteria.where("name")
                            .regex(keyword, "i")
            );
        }

        // 3. Category filter

        if (filterRequest.getCategoryId() != null) {

            criteriaList.add(
                    Criteria.where("categoryId")
                            .is(filterRequest.getCategoryId())
            );
        }

        // 4. Brand filter

        if (filterRequest.getBrandId() != null) {

            criteriaList.add(
                    Criteria.where("brandId")
                            .is(filterRequest.getBrandId())
            );
        }

        // 5. Minimum price filter

        if (filterRequest.getMinPrice() != null) {

            criteriaList.add(
                    Criteria.where("price")
                            .gte(filterRequest.getMinPrice())
            );
        }

        // 6. Maximum price filter

        if (filterRequest.getMaxPrice() != null) {

            criteriaList.add(
                    Criteria.where("price")
                            .lte(filterRequest.getMaxPrice())
            );
        }

        // 7. Minimum rating filter

        if (filterRequest.getMinimumRating() != null) {

            criteriaList.add(
                    Criteria.where("averageRating")
                            .gte(filterRequest.getMinimumRating())
            );
        }

        // 8. Active status filter

        if (filterRequest.getActive() != null) {

            // Only ADMIN and SELLER can request inactive products.
            // Public users must never see inactive products.

            if (admin || seller) {

                criteriaList.add(
                        Criteria.where("active")
                                .is(filterRequest.getActive())
                );

            } else if (Boolean.TRUE.equals(filterRequest.getActive())) {

                criteriaList.add(
                        Criteria.where("active").is(true)
                );
            }
        }

        // 9. Build MongoDB query

        Query query = new Query();

        if (!criteriaList.isEmpty()) {

            query.addCriteria(
                    new Criteria().andOperator(
                            criteriaList.toArray(new Criteria[0])
                    )
            );
        }

        // 10. Count matching documents before pagination

        Query countQuery = Query.of(query)
                .limit(-1)
                .skip(-1);

        long totalElements = mongoTemplate.count(
                countQuery,
                Product.class
        );

        // 11. Apply pagination and sorting

        query.with(pageable);

        // 12. Fetch products

        List<Product> products = mongoTemplate.find(
                query,
                Product.class
        );

        return new PageImpl<>(
                products,
                pageable,
                totalElements
        );
    }
}
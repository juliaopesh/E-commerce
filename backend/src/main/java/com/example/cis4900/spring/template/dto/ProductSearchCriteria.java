package com.example.cis4900.spring.template.dto;

import java.math.BigDecimal;

public record ProductSearchCriteria(
        String keyword,
        String category,
        String country,
        BigDecimal minPrice,
        BigDecimal maxPrice,
        Boolean inStock,
        int page,
        int size,
        String sort
) {

    private static final int MIN_PAGE_INDEX = 0;
    private static final int DEFAULT_PAGE_SIZE = 20;
    private static final int MAX_PAGE_SIZE = 100;

    public ProductSearchCriteria {
        if (page < MIN_PAGE_INDEX) {
            page = MIN_PAGE_INDEX;
        }
        if (size <= 0) {
            size = DEFAULT_PAGE_SIZE;
        }
        if (size > MAX_PAGE_SIZE) {
            size = MAX_PAGE_SIZE;
        }
    }
}

package com.example.cis4900.spring.template.dto;

import java.math.BigDecimal;

public record ProductDto(
        Long id,
        String sku,
        String name,
        String category,
        BigDecimal price,
        Integer availableQuantity,
        String description,
        String imageUrl,
        boolean trending,
        int popularityScore,
        String trendReason,
        String country

) {
}

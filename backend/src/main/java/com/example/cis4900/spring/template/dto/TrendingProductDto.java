package com.example.cis4900.spring.template.dto;

import java.math.BigDecimal;

/**
 * Lightweight projection used by the UI to showcase the top products that are currently trending.
 */
public record TrendingProductDto(
        Long id,
        String sku,
        String name,
        String category,
        BigDecimal price,
        Integer availableQuantity,
        int popularityScore,
        String trendReason
) {
}

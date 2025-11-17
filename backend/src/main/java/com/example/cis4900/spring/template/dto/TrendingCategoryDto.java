package com.example.cis4900.spring.template.dto;

/**
 * Represents a category level rollup for the trending dashboard.
 */
public record TrendingCategoryDto(
        String name,
        int totalPurchases,
        int productCount,
        double shareOfActivity
) {
}

package com.example.cis4900.spring.template.dto;

import java.util.List;

public record TrendingInsightsResponse(
        List<TrendingProductDto> products,
        List<TrendingCategoryDto> categories,
        String refreshedAt,
        int productsAnalyzed
) {
}

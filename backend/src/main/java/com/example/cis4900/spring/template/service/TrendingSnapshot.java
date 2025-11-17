package com.example.cis4900.spring.template.service;

import com.example.cis4900.spring.template.dto.TrendingCategoryDto;
import com.example.cis4900.spring.template.dto.TrendingProductDto;
import java.time.Instant;
import java.util.List;
import java.util.Map;

public record TrendingSnapshot(
        Map<Long, PopularityInfo> popularityByProductId,
        List<TrendingProductDto> trendingProducts,
        List<TrendingCategoryDto> trendingCategories,
        Instant generatedAt
) {
}

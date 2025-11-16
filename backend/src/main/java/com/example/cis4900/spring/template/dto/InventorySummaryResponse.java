package com.example.cis4900.spring.template.dto;

import java.util.List;

public record InventorySummaryResponse(
        List<ProductInventoryDto> products,
        List<CategoryTotalDto> categoryTotals,
        InventorySummary overallSummary
) {
    public record InventorySummary(
            Integer totalProducts,
            Integer totalQuantity,
            Integer categoriesCount
    ) {
    }
}


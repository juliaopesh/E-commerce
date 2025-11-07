package com.example.cis4900.spring.template.dto;

import java.util.List;

public record ProductSearchResponse(
        List<ProductDto> products,
        long total,
        int page,
        int size
) {
}


package com.example.cis4900.spring.template.dto;

public record CategoryTotalDto(
        String category,
        Integer totalQuantity,
        Integer productCount
) {
}


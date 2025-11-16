package com.example.cis4900.spring.template.dto;

public record ProductInventoryDto(
        Long id,
        String sku,
        String name,
        String category,
        Integer quantity
) {
}


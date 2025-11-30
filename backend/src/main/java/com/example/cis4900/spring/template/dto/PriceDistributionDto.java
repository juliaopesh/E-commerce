package com.example.cis4900.spring.template.dto;

import java.math.BigDecimal;

public record PriceDistributionDto(
        BigDecimal rangeStart,
        BigDecimal rangeEnd,
        long count
) {
}

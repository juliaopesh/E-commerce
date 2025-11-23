package com.example.cis4900.spring.template.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record UpdateQuantityRequest(
        @NotNull
        @Min(0)
        Integer quantity
) {
}

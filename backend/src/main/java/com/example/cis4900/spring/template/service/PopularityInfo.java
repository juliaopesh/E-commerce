package com.example.cis4900.spring.template.service;

/**
 * Small value object describing how popular a given product currently is.
 */
public record PopularityInfo(
        int score,
        int rank,
        String reason
) {
}

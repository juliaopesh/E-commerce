package com.example.cis4900.spring.template.controller;

import com.example.cis4900.spring.template.dto.TrendingInsightsResponse;
import com.example.cis4900.spring.template.service.TrendingInsightsService;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/products/trending")
@Validated
@CrossOrigin(origins = "*")
public class TrendingInsightsController {

    private final TrendingInsightsService trendingInsightsService;

    public TrendingInsightsController(final TrendingInsightsService trendingInsightsService) {
        this.trendingInsightsService = trendingInsightsService;
    }

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public TrendingInsightsResponse getTrendingInsights() {
        return trendingInsightsService.getTrendingInsights();
    }
}

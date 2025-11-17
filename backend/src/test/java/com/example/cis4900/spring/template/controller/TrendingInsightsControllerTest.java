package com.example.cis4900.spring.template.controller;

import com.example.cis4900.spring.template.dto.TrendingCategoryDto;
import com.example.cis4900.spring.template.dto.TrendingInsightsResponse;
import com.example.cis4900.spring.template.dto.TrendingProductDto;
import com.example.cis4900.spring.template.service.TrendingInsightsService;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TrendingInsightsController.class)
class TrendingInsightsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TrendingInsightsService trendingInsightsService;

    @Test
    void getTrendingInsights_ReturnsSnapshot() throws Exception {
        TrendingProductDto trendingProduct = new TrendingProductDto(
                10L,
                "LOCAL-1",
                "Small Batch Jam",
                "Food & Beverage",
                new BigDecimal("12.00"),
                18,
                92,
                "Neighborhood favorite"
        );
        TrendingCategoryDto trendingCategory = new TrendingCategoryDto(
                "Food & Beverage",
                245,
                12,
                38.5
        );
        TrendingInsightsResponse response = new TrendingInsightsResponse(
                List.of(trendingProduct),
                List.of(trendingCategory),
                "2025-01-01T12:00:00Z",
                128
        );
        when(trendingInsightsService.getTrendingInsights()).thenReturn(response);

        mockMvc.perform(get("/api/products/trending"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.products[0].name").value("Small Batch Jam"))
                .andExpect(jsonPath("$.categories[0].name").value("Food & Beverage"))
                .andExpect(jsonPath("$.productsAnalyzed").value(128))
                .andExpect(jsonPath("$.refreshedAt").value("2025-01-01T12:00:00Z"));
    }
}

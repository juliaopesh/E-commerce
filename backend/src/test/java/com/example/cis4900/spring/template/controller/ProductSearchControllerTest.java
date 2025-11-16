package com.example.cis4900.spring.template.controller;

import com.example.cis4900.spring.template.dto.ProductDto;
import com.example.cis4900.spring.template.dto.ProductSearchCriteria;
import com.example.cis4900.spring.template.dto.ProductSearchResponse;
import com.example.cis4900.spring.template.service.ProductSearchService;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import com.example.cis4900.spring.template.config.TestExceptionHandlerConfig;
import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.LoggerContext;
import org.junit.jupiter.api.BeforeEach;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductSearchController.class)
@Import(TestExceptionHandlerConfig.class)
class ProductSearchControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductSearchService productSearchService;

    @BeforeEach
    void setUp() {
        LoggerContext loggerContext = (LoggerContext) LoggerFactory.getILoggerFactory();
        Logger logger = loggerContext.getLogger("com.example.cis4900.spring.template.controller.ProductSearchController");
        logger.setLevel(Level.DEBUG);
    }

    @Test
    void searchProducts_WithNoParameters_ReturnsOk() throws Exception {
        ProductSearchResponse response = new ProductSearchResponse(
                List.of(), 0, 0, 20
        );
        when(productSearchService.search(any(ProductSearchCriteria.class)))
                .thenReturn(response);

        mockMvc.perform(get("/api/products/search"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.total").value(0))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(20));
    }

    @Test
    void searchProducts_WithKeyword_ReturnsMatchingProducts() throws Exception {
        ProductDto product = new ProductDto(
                1L, "SKU001", "Test Product", "Home & Kitchen",
                new BigDecimal("19.99"), 10, "Description", "http://example.com/image.jpg", "United Kingdom"
        );
        ProductSearchResponse response = new ProductSearchResponse(
                List.of(product), 1, 0, 20
        );
        when(productSearchService.search(any(ProductSearchCriteria.class)))
                .thenReturn(response);

        mockMvc.perform(get("/api/products/search")
                        .param("keyword", "Test"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.products[0].name").value("Test Product"))
                .andExpect(jsonPath("$.products[0].category").value("Home & Kitchen"));
    }

    @Test
    void searchProducts_WithCategory_ReturnsMatchingProducts() throws Exception {
        ProductDto product = new ProductDto(
                1L, "SKU001", "Test Product", "Home & Kitchen",
                new BigDecimal("19.99"), 10, "Description", "http://example.com/image.jpg", "United Kingdom"
        );
        ProductSearchResponse response = new ProductSearchResponse(
                List.of(product), 1, 0, 20
        );
        when(productSearchService.search(any(ProductSearchCriteria.class)))
                .thenReturn(response);

        mockMvc.perform(get("/api/products/search")
                        .param("category", "Home & Kitchen"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.products[0].category").value("Home & Kitchen"));
    }

    @Test
    void searchProducts_WithCountry_ReturnsMatchingProducts() throws Exception {
        ProductDto product = new ProductDto(
                1L, "SKU001", "Test Product", "Home & Kitchen",
                new BigDecimal("19.99"), 10, "Description", "http://example.com/image.jpg", "United Kingdom"
        );
        ProductSearchResponse response = new ProductSearchResponse(
                List.of(product), 1, 0, 20
        );
        when(productSearchService.search(any(ProductSearchCriteria.class)))
                .thenReturn(response);

        mockMvc.perform(get("/api/products/search")
                        .param("country", "United Kingdom"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.products[0].country").value("United Kingdom"));
    }

    @Test
    void searchProducts_WithPriceRange_ReturnsMatchingProducts() throws Exception {
        ProductDto product = new ProductDto(
                1L, "SKU001", "Test Product", "Home & Kitchen",
                new BigDecimal("19.99"), 10, "Description", "http://example.com/image.jpg", "United Kingdom"
        );
        ProductSearchResponse response = new ProductSearchResponse(
                List.of(product), 1, 0, 20
        );
        when(productSearchService.search(any(ProductSearchCriteria.class)))
                .thenReturn(response);

        mockMvc.perform(get("/api/products/search")
                        .param("minPrice", "10.00")
                        .param("maxPrice", "30.00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1));
    }

    @Test
    void searchProducts_WithInStockFilter_ReturnsInStockProducts() throws Exception {
        ProductDto product = new ProductDto(
                1L, "SKU001", "Test Product", "Home & Kitchen",
                new BigDecimal("19.99"), 10, "Description", "http://example.com/image.jpg", "United Kingdom"
        );
        ProductSearchResponse response = new ProductSearchResponse(
                List.of(product), 1, 0, 20
        );
        when(productSearchService.search(any(ProductSearchCriteria.class)))
                .thenReturn(response);

        mockMvc.perform(get("/api/products/search")
                        .param("inStock", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1));
    }

    @Test
    void searchProducts_WithInvalidPriceRange_ReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/products/search")
                        .param("minPrice", "30.00")
                        .param("maxPrice", "10.00"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void searchProducts_WithCombinedFilters_ReturnsMatchingProducts() throws Exception {
        ProductDto product = new ProductDto(
                1L, "SKU001", "Test Product", "Home & Kitchen",
                new BigDecimal("19.99"), 10, "Description", "http://example.com/image.jpg", "United Kingdom"
        );
        ProductSearchResponse response = new ProductSearchResponse(
                List.of(product), 1, 0, 20
        );
        when(productSearchService.search(any(ProductSearchCriteria.class)))
                .thenReturn(response);

        mockMvc.perform(get("/api/products/search")
                        .param("keyword", "Test")
                        .param("category", "Home & Kitchen")
                        .param("country", "United Kingdom")
                        .param("minPrice", "10.00")
                        .param("maxPrice", "30.00")
                        .param("inStock", "true")
                        .param("sort", "name,ASC"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.products[0].name").value("Test Product"));
    }
}
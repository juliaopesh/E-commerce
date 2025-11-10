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
        // Enable debug logging to ensure LOG.debug line is covered
        LoggerContext loggerContext = (LoggerContext) LoggerFactory.getILoggerFactory();
        Logger logger = loggerContext.getLogger("com.example.cis4900.spring.template.controller.ProductSearchController");
        logger.setLevel(Level.DEBUG);
    }

    @Test
    void searchProducts_WithNoParameters_ReturnsOk() throws Exception {
        // Given
        ProductSearchResponse response = new ProductSearchResponse(
                List.of(), 0, 0, 20
        );
        when(productSearchService.search(any(ProductSearchCriteria.class)))
                .thenReturn(response);

        // When & Then
        mockMvc.perform(get("/api/products/search"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.total").value(0))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(20));
    }

    @Test
    void searchProducts_WithKeyword_ReturnsMatchingProducts() throws Exception {
        // Given
        ProductDto product = new ProductDto(
                1L, "SKU001", "Test Product", "Home & Kitchen",
                new BigDecimal("19.99"), 10, "Description", "http://example.com/image.jpg"
        );
        ProductSearchResponse response = new ProductSearchResponse(
                List.of(product), 1, 0, 20
        );
        when(productSearchService.search(any(ProductSearchCriteria.class)))
                .thenReturn(response);

        // When & Then
        mockMvc.perform(get("/api/products/search")
                        .param("keyword", "Test"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.products[0].name").value("Test Product"))
                .andExpect(jsonPath("$.products[0].category").value("Home & Kitchen"));
    }

    @Test
    void searchProducts_WithCategory_ReturnsMatchingProducts() throws Exception {
        // Given
        ProductDto product = new ProductDto(
                1L, "SKU001", "Test Product", "Home & Kitchen",
                new BigDecimal("19.99"), 10, "Description", "http://example.com/image.jpg"
        );
        ProductSearchResponse response = new ProductSearchResponse(
                List.of(product), 1, 0, 20
        );
        when(productSearchService.search(any(ProductSearchCriteria.class)))
                .thenReturn(response);

        // When & Then
        mockMvc.perform(get("/api/products/search")
                        .param("category", "Home & Kitchen"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.products[0].category").value("Home & Kitchen"));
    }

    @Test
    void searchProducts_WithPriceRange_ReturnsMatchingProducts() throws Exception {
        // Given
        ProductDto product = new ProductDto(
                1L, "SKU001", "Test Product", "Home & Kitchen",
                new BigDecimal("19.99"), 10, "Description", "http://example.com/image.jpg"
        );
        ProductSearchResponse response = new ProductSearchResponse(
                List.of(product), 1, 0, 20
        );
        when(productSearchService.search(any(ProductSearchCriteria.class)))
                .thenReturn(response);

        // When & Then
        mockMvc.perform(get("/api/products/search")
                        .param("minPrice", "10.00")
                        .param("maxPrice", "30.00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1));
    }

    @Test
    void searchProducts_WithInStockFilter_ReturnsInStockProducts() throws Exception {
        // Given
        ProductDto product = new ProductDto(
                1L, "SKU001", "Test Product", "Home & Kitchen",
                new BigDecimal("19.99"), 10, "Description", "http://example.com/image.jpg"
        );
        ProductSearchResponse response = new ProductSearchResponse(
                List.of(product), 1, 0, 20
        );
        when(productSearchService.search(any(ProductSearchCriteria.class)))
                .thenReturn(response);

        // When & Then
        mockMvc.perform(get("/api/products/search")
                        .param("inStock", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1));
    }

    @Test
    void searchProducts_WithPagination_ReturnsCorrectPage() throws Exception {
        // Given
        ProductSearchResponse response = new ProductSearchResponse(
                List.of(), 100, 1, 10
        );
        when(productSearchService.search(any(ProductSearchCriteria.class)))
                .thenReturn(response);

        // When & Then
        mockMvc.perform(get("/api/products/search")
                        .param("page", "1")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.size").value(10))
                .andExpect(jsonPath("$.total").value(100));
    }

    @Test
    void searchProducts_WithSorting_ReturnsSortedProducts() throws Exception {
        // Given
        ProductDto product1 = new ProductDto(
                1L, "SKU001", "A Product", "Home & Kitchen",
                new BigDecimal("19.99"), 10, "Description", "http://example.com/image.jpg"
        );
        ProductDto product2 = new ProductDto(
                2L, "SKU002", "B Product", "Electronics",
                new BigDecimal("29.99"), 5, "Description", "http://example.com/image2.jpg"
        );
        ProductSearchResponse response = new ProductSearchResponse(
                List.of(product1, product2), 2, 0, 20
        );
        when(productSearchService.search(any(ProductSearchCriteria.class)))
                .thenReturn(response);

        // When & Then
        mockMvc.perform(get("/api/products/search")
                        .param("sort", "name,ASC"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(2));
    }

    @Test
    void searchProducts_WithInvalidPriceRange_ReturnsBadRequest() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/products/search")
                        .param("minPrice", "30.00")
                        .param("maxPrice", "10.00"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void searchProducts_WithValidPriceRange_ReturnsOk() throws Exception {
        // Given
        ProductSearchResponse response = new ProductSearchResponse(
                List.of(), 0, 0, 20
        );
        when(productSearchService.search(any(ProductSearchCriteria.class)))
                .thenReturn(response);

        // When & Then - both prices set and valid (minPrice < maxPrice)
        mockMvc.perform(get("/api/products/search")
                        .param("minPrice", "10.00")
                        .param("maxPrice", "30.00"))
                .andExpect(status().isOk());
    }

    @Test
    void searchProducts_WithEqualPrices_ReturnsOk() throws Exception {
        // Given
        ProductSearchResponse response = new ProductSearchResponse(
                List.of(), 0, 0, 20
        );
        when(productSearchService.search(any(ProductSearchCriteria.class)))
                .thenReturn(response);

        // When & Then - both prices set and equal (minPrice == maxPrice, which is valid)
        mockMvc.perform(get("/api/products/search")
                        .param("minPrice", "20.00")
                        .param("maxPrice", "20.00"))
                .andExpect(status().isOk());
    }

    @Test
    void searchProducts_WithNegativePage_ReturnsBadRequest() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/products/search")
                        .param("page", "-1"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void searchProducts_WithZeroSize_ReturnsBadRequest() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/products/search")
                        .param("size", "0"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void searchProducts_WithEmptyResults_ReturnsEmptyList() throws Exception {
        // Given
        ProductSearchResponse response = new ProductSearchResponse(
                List.of(), 0, 0, 20
        );
        when(productSearchService.search(any(ProductSearchCriteria.class)))
                .thenReturn(response);

        // When & Then
        mockMvc.perform(get("/api/products/search")
                        .param("keyword", "NonExistentProduct"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(0))
                .andExpect(jsonPath("$.products").isEmpty());
    }

    @Test
    void searchProducts_WithCombinedFilters_ReturnsMatchingProducts() throws Exception {
        // Given
        ProductDto product = new ProductDto(
                1L, "SKU001", "Test Product", "Home & Kitchen",
                new BigDecimal("19.99"), 10, "Description", "http://example.com/image.jpg"
        );
        ProductSearchResponse response = new ProductSearchResponse(
                List.of(product), 1, 0, 20
        );
        when(productSearchService.search(any(ProductSearchCriteria.class)))
                .thenReturn(response);

        // When & Then
        mockMvc.perform(get("/api/products/search")
                        .param("keyword", "Test")
                        .param("category", "Home & Kitchen")
                        .param("minPrice", "10.00")
                        .param("maxPrice", "30.00")
                        .param("inStock", "true")
                        .param("sort", "name,ASC"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1))
                .andExpect(jsonPath("$.products[0].name").value("Test Product"));
    }

    @Test
    void searchProducts_WithOnlyMinPrice_ReturnsMatchingProducts() throws Exception {
        // Given
        ProductDto product = new ProductDto(
                1L, "SKU001", "Test Product", "Home & Kitchen",
                new BigDecimal("19.99"), 10, "Description", "http://example.com/image.jpg"
        );
        ProductSearchResponse response = new ProductSearchResponse(
                List.of(product), 1, 0, 20
        );
        when(productSearchService.search(any(ProductSearchCriteria.class)))
                .thenReturn(response);

        // When & Then
        mockMvc.perform(get("/api/products/search")
                        .param("minPrice", "10.00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1));
    }

    @Test
    void searchProducts_WithOnlyMaxPrice_ReturnsMatchingProducts() throws Exception {
        // Given
        ProductDto product = new ProductDto(
                1L, "SKU001", "Test Product", "Home & Kitchen",
                new BigDecimal("19.99"), 10, "Description", "http://example.com/image.jpg"
        );
        ProductSearchResponse response = new ProductSearchResponse(
                List.of(product), 1, 0, 20
        );
        when(productSearchService.search(any(ProductSearchCriteria.class)))
                .thenReturn(response);

        // When & Then
        mockMvc.perform(get("/api/products/search")
                        .param("maxPrice", "30.00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1));
    }

    @Test
    void searchProducts_WithInStockFalse_ReturnsAllProducts() throws Exception {
        // Given
        ProductDto product = new ProductDto(
                1L, "SKU001", "Test Product", "Home & Kitchen",
                new BigDecimal("19.99"), 10, "Description", "http://example.com/image.jpg"
        );
        ProductSearchResponse response = new ProductSearchResponse(
                List.of(product), 1, 0, 20
        );
        when(productSearchService.search(any(ProductSearchCriteria.class)))
                .thenReturn(response);

        // When & Then
        mockMvc.perform(get("/api/products/search")
                        .param("inStock", "false"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1));
    }

    @Test
    void searchProducts_WithSortDesc_ReturnsSortedProducts() throws Exception {
        // Given
        ProductDto product1 = new ProductDto(
                1L, "SKU001", "A Product", "Home & Kitchen",
                new BigDecimal("19.99"), 10, "Description", "http://example.com/image.jpg"
        );
        ProductDto product2 = new ProductDto(
                2L, "SKU002", "B Product", "Electronics",
                new BigDecimal("29.99"), 5, "Description", "http://example.com/image2.jpg"
        );
        ProductSearchResponse response = new ProductSearchResponse(
                List.of(product2, product1), 2, 0, 20
        );
        when(productSearchService.search(any(ProductSearchCriteria.class)))
                .thenReturn(response);

        // When & Then
        mockMvc.perform(get("/api/products/search")
                        .param("sort", "name,DESC"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(2));
    }

    @Test
    void searchProducts_WithSortByPrice_ReturnsSortedProducts() throws Exception {
        // Given
        ProductDto product = new ProductDto(
                1L, "SKU001", "Test Product", "Home & Kitchen",
                new BigDecimal("19.99"), 10, "Description", "http://example.com/image.jpg"
        );
        ProductSearchResponse response = new ProductSearchResponse(
                List.of(product), 1, 0, 20
        );
        when(productSearchService.search(any(ProductSearchCriteria.class)))
                .thenReturn(response);

        // When & Then
        mockMvc.perform(get("/api/products/search")
                        .param("sort", "price,ASC"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1));
    }

    @Test
    void searchProducts_WithSortByCategory_ReturnsSortedProducts() throws Exception {
        // Given
        ProductDto product = new ProductDto(
                1L, "SKU001", "Test Product", "Home & Kitchen",
                new BigDecimal("19.99"), 10, "Description", "http://example.com/image.jpg"
        );
        ProductSearchResponse response = new ProductSearchResponse(
                List.of(product), 1, 0, 20
        );
        when(productSearchService.search(any(ProductSearchCriteria.class)))
                .thenReturn(response);

        // When & Then
        mockMvc.perform(get("/api/products/search")
                        .param("sort", "category,ASC"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1));
    }

    @Test
    void searchProducts_WithSortByAvailableQuantity_ReturnsSortedProducts() throws Exception {
        // Given
        ProductDto product = new ProductDto(
                1L, "SKU001", "Test Product", "Home & Kitchen",
                new BigDecimal("19.99"), 10, "Description", "http://example.com/image.jpg"
        );
        ProductSearchResponse response = new ProductSearchResponse(
                List.of(product), 1, 0, 20
        );
        when(productSearchService.search(any(ProductSearchCriteria.class)))
                .thenReturn(response);

        // When & Then
        mockMvc.perform(get("/api/products/search")
                        .param("sort", "availableQuantity,ASC"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(1));
    }
}


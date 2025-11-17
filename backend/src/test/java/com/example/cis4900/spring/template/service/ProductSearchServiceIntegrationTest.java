package com.example.cis4900.spring.template.service;

import com.example.cis4900.spring.template.dto.ProductSearchCriteria;
import com.example.cis4900.spring.template.dto.ProductSearchResponse;
import com.example.cis4900.spring.template.model.Product;
import com.example.cis4900.spring.template.repository.ProductRepository;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.LoggerContext;
import org.slf4j.LoggerFactory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
@Import({ProductSearchService.class, TrendingInsightsService.class})
@TestPropertySource(properties = {
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
class ProductSearchServiceIntegrationTest {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ProductSearchService productSearchService;

    private Product testProduct1;
    private Product testProduct2;
    private Product testProduct3;

    @BeforeEach
    void setUp() {
        LoggerContext loggerContext = (LoggerContext) LoggerFactory.getILoggerFactory();
        Logger logger = loggerContext.getLogger("com.example.cis4900.spring.template.service.ProductSearchService");
        logger.setLevel(Level.DEBUG);

        testProduct1 = new Product(
                "SKU001",
                "Test Product 1",
                "Home & Kitchen",
                new BigDecimal("19.99"),
                10,
                "Test description 1",
                "http://example.com/image1.jpg",
                "United Kingdom"
        );

        testProduct2 = new Product(
                "SKU002",
                "Test Product 2",
                "Electronics & Gadgets",
                new BigDecimal("49.99"),
                0,
                "Test description 2",
                "http://example.com/image2.jpg",
                "Germany"
        );

        testProduct3 = new Product(
                "SKU003",
                "Test Product 3",
                "Toys & Games",
                new BigDecimal("9.99"),
                5,
                "Test description 3",
                "http://example.com/image3.jpg",
                "France"
        );

        productRepository.saveAll(List.of(testProduct1, testProduct2, testProduct3));
    }

    @Test
    void search_WithNoCriteria_ReturnsAllProducts() {
        ProductSearchCriteria criteria = new ProductSearchCriteria(
                null, null, null, null, null, null, 0, 20, null
        );

        ProductSearchResponse response = productSearchService.search(criteria);

        assertNotNull(response);
        assertEquals(3, response.products().size());
        assertEquals(3, response.total());
    }

    @Test
    void search_WithKeyword_ReturnsMatchingProducts() {
        ProductSearchCriteria criteria = new ProductSearchCriteria(
                "Product 1", null, null, null, null, null, 0, 20, null
        );

        ProductSearchResponse response = productSearchService.search(criteria);

        assertNotNull(response);
        assertEquals(1, response.products().size());
        assertEquals("Test Product 1", response.products().get(0).name());
    }

    @Test
    void search_WithCategory_ReturnsMatchingProducts() {
        ProductSearchCriteria criteria = new ProductSearchCriteria(
                null, "Home & Kitchen", null, null, null, null, 0, 20, null
        );

        ProductSearchResponse response = productSearchService.search(criteria);

        assertNotNull(response);
        assertEquals(1, response.products().size());
        assertEquals("Home & Kitchen", response.products().get(0).category());
    }

    @Test
    void search_WithCountry_ReturnsMatchingProducts() {
        ProductSearchCriteria criteria = new ProductSearchCriteria(
                null, null, "United Kingdom", null, null, null, 0, 20, null
        );

        ProductSearchResponse response = productSearchService.search(criteria);

        assertNotNull(response);
        assertEquals(1, response.products().size());
        assertEquals("United Kingdom", response.products().get(0).country());
    }

    @Test
    void search_WithPriceRange_ReturnsMatchingProducts() {
        ProductSearchCriteria criteria = new ProductSearchCriteria(
                null, null, null, new BigDecimal("5.00"), new BigDecimal("25.00"), null, 0, 20, null
        );

        ProductSearchResponse response = productSearchService.search(criteria);

        assertNotNull(response);
        assertEquals(2, response.products().size());
    }

    @Test
    void search_WithInStockFilter_ReturnsMatchingProducts() {
        ProductSearchCriteria criteria = new ProductSearchCriteria(
                null, null, null, null, null, true, 0, 20, null
        );

        ProductSearchResponse response = productSearchService.search(criteria);

        assertNotNull(response);
        assertTrue(response.products().size() >= 2);
        assertTrue(response.products().stream()
                .allMatch(p -> p.availableQuantity() != null && p.availableQuantity() > 0));
    }

    @Test
    void search_WithCombinedFilters_ReturnsMatchingProducts() {
        ProductSearchCriteria criteria = new ProductSearchCriteria(
                "Product",
                "Home & Kitchen",
                null,
                new BigDecimal("10.00"),
                new BigDecimal("30.00"),
                true,
                0,
                20,
                "name,ASC"
        );

        ProductSearchResponse response = productSearchService.search(criteria);

        assertNotNull(response);
        assertEquals(1, response.products().size());
        assertEquals("Test Product 1", response.products().get(0).name());
    }

    @Test
    void search_WithSortByPrice_ReturnsMatchingProducts() {
        ProductSearchCriteria criteria = new ProductSearchCriteria(
                null, null, null, null, null, null, 0, 20, "price,ASC"
        );

        ProductSearchResponse response = productSearchService.search(criteria);

        assertNotNull(response);
        assertEquals(3, response.products().size());
    }
}
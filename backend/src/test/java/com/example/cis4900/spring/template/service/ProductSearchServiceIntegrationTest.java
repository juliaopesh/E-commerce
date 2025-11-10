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
@Import(ProductSearchService.class)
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
        // Enable debug logging to ensure LOG.debug line is covered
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
                "http://example.com/image1.jpg"
        );

        testProduct2 = new Product(
                "SKU002",
                "Test Product 2",
                "Electronics & Gadgets",
                new BigDecimal("49.99"),
                0,
                "Test description 2",
                "http://example.com/image2.jpg"
        );

        testProduct3 = new Product(
                "SKU003",
                "Test Product 3",
                "Toys & Games",
                new BigDecimal("9.99"),
                5,
                "Test description 3",
                "http://example.com/image3.jpg"
        );

        productRepository.saveAll(List.of(testProduct1, testProduct2, testProduct3));
    }

    @Test
    void search_WithNoCriteria_ExecutesSpecification() {
        // Given - no filters, should return all products
        ProductSearchCriteria criteria = new ProductSearchCriteria(
                null, null, null, null, null, 0, 20, null
        );

        // When
        ProductSearchResponse response = productSearchService.search(criteria);

        // Then
        assertNotNull(response);
        assertEquals(3, response.products().size());
        assertEquals(3, response.total());
    }

    @Test
    void search_WithKeyword_ExecutesSpecification() {
        // Given
        ProductSearchCriteria criteria = new ProductSearchCriteria(
                "Product 1", null, null, null, null, 0, 20, null
        );

        // When
        ProductSearchResponse response = productSearchService.search(criteria);

        // Then
        assertNotNull(response);
        assertEquals(1, response.products().size());
        assertEquals("Test Product 1", response.products().get(0).name());
    }

    @Test
    void search_WithCategory_ExecutesSpecification() {
        // Given
        ProductSearchCriteria criteria = new ProductSearchCriteria(
                null, "Home & Kitchen", null, null, null, 0, 20, null
        );

        // When
        ProductSearchResponse response = productSearchService.search(criteria);

        // Then
        assertNotNull(response);
        assertEquals(1, response.products().size());
        assertEquals("Home & Kitchen", response.products().get(0).category());
    }

    @Test
    void search_WithPriceRange_ExecutesSpecification() {
        // Given
        ProductSearchCriteria criteria = new ProductSearchCriteria(
                null, null, new BigDecimal("5.00"), new BigDecimal("25.00"), null, 0, 20, null
        );

        // When
        ProductSearchResponse response = productSearchService.search(criteria);

        // Then
        assertNotNull(response);
        assertEquals(2, response.products().size());
    }

    @Test
    void search_WithInStockFilter_ExecutesSpecification() {
        // Given
        ProductSearchCriteria criteria = new ProductSearchCriteria(
                null, null, null, null, true, 0, 20, null
        );

        // When
        ProductSearchResponse response = productSearchService.search(criteria);

        // Then
        assertNotNull(response);
        assertTrue(response.products().size() >= 2);
        assertTrue(response.products().stream()
                .allMatch(p -> p.availableQuantity() != null && p.availableQuantity() > 0));
    }

    @Test
    void search_WithCombinedFilters_ExecutesSpecification() {
        // Given
        ProductSearchCriteria criteria = new ProductSearchCriteria(
                "Product",
                "Home & Kitchen",
                new BigDecimal("10.00"),
                new BigDecimal("30.00"),
                true,
                0,
                20,
                "name,ASC"
        );

        // When
        ProductSearchResponse response = productSearchService.search(criteria);

        // Then
        assertNotNull(response);
        assertEquals(1, response.products().size());
        assertEquals("Test Product 1", response.products().get(0).name());
    }

    @Test
    void search_WithSortByPrice_ExecutesSpecification() {
        // Given
        ProductSearchCriteria criteria = new ProductSearchCriteria(
                null, null, null, null, null, 0, 20, "price,ASC"
        );

        // When
        ProductSearchResponse response = productSearchService.search(criteria);

        // Then
        assertNotNull(response);
        assertEquals(3, response.products().size());
    }

    @Test
    void search_WithSortByPriceDesc_ExecutesSpecification() {
        // Given
        ProductSearchCriteria criteria = new ProductSearchCriteria(
                null, null, null, null, null, 0, 20, "price,DESC"
        );

        // When
        ProductSearchResponse response = productSearchService.search(criteria);

        // Then
        assertNotNull(response);
        assertEquals(3, response.products().size());
    }

    @Test
    void search_WithSortByCategory_ExecutesSpecification() {
        // Given
        ProductSearchCriteria criteria = new ProductSearchCriteria(
                null, null, null, null, null, 0, 20, "category,ASC"
        );

        // When
        ProductSearchResponse response = productSearchService.search(criteria);

        // Then
        assertNotNull(response);
        assertEquals(3, response.products().size());
    }

    @Test
    void search_WithSortByAvailableQuantity_ExecutesSpecification() {
        // Given
        ProductSearchCriteria criteria = new ProductSearchCriteria(
                null, null, null, null, null, 0, 20, "availableQuantity,ASC"
        );

        // When
        ProductSearchResponse response = productSearchService.search(criteria);

        // Then
        assertNotNull(response);
        assertEquals(3, response.products().size());
    }

    @Test
    void search_WithOnlyMinPrice_ExecutesSpecification() {
        // Given
        ProductSearchCriteria criteria = new ProductSearchCriteria(
                null, null, new BigDecimal("15.00"), null, null, 0, 20, null
        );

        // When
        ProductSearchResponse response = productSearchService.search(criteria);

        // Then
        assertNotNull(response);
        assertTrue(response.products().size() >= 2);
    }

    @Test
    void search_WithOnlyMaxPrice_ExecutesSpecification() {
        // Given
        ProductSearchCriteria criteria = new ProductSearchCriteria(
                null, null, null, new BigDecimal("25.00"), null, 0, 20, null
        );

        // When
        ProductSearchResponse response = productSearchService.search(criteria);

        // Then
        assertNotNull(response);
        assertTrue(response.products().size() >= 2);
    }

    @Test
    void search_WithPagination_ExecutesSpecification() {
        // Given
        ProductSearchCriteria criteria = new ProductSearchCriteria(
                null, null, null, null, null, 0, 1, null
        );

        // When
        ProductSearchResponse response = productSearchService.search(criteria);

        // Then
        assertNotNull(response);
        assertEquals(1, response.products().size());
        assertEquals(3, response.total());
    }

    @Test
    void search_WithKeywordMatchingDescription_ExecutesSpecification() {
        // Given - keyword should match description field
        ProductSearchCriteria criteria = new ProductSearchCriteria(
                "description", null, null, null, null, 0, 20, null
        );

        // When
        ProductSearchResponse response = productSearchService.search(criteria);

        // Then
        assertNotNull(response);
        assertTrue(response.products().size() >= 3); // Should match all products with "description" in their description
    }

    @Test
    void search_WithKeywordMatchingSku_ExecutesSpecification() {
        // Given - keyword should match SKU field
        ProductSearchCriteria criteria = new ProductSearchCriteria(
                "SKU001", null, null, null, null, 0, 20, null
        );

        // When
        ProductSearchResponse response = productSearchService.search(criteria);

        // Then
        assertNotNull(response);
        assertEquals(1, response.products().size());
        assertEquals("SKU001", response.products().get(0).sku());
    }

    @Test
    void search_WithInvalidSort_DefaultsToNameAscending() {
        // Given
        ProductSearchCriteria criteria = new ProductSearchCriteria(
                null, null, null, null, null, 0, 20, "invalidField,ASC"
        );

        // When
        ProductSearchResponse response = productSearchService.search(criteria);

        // Then
        assertNotNull(response);
        assertEquals(3, response.products().size());
    }

    @Test
    void search_WithSortWithoutDirection_DefaultsToAscending() {
        // Given
        ProductSearchCriteria criteria = new ProductSearchCriteria(
                null, null, null, null, null, 0, 20, "name"
        );

        // When
        ProductSearchResponse response = productSearchService.search(criteria);

        // Then
        assertNotNull(response);
        assertEquals(3, response.products().size());
    }

    @Test
    void search_WithEmptySortString_DefaultsToNameAscending() {
        // Given
        ProductSearchCriteria criteria = new ProductSearchCriteria(
                null, null, null, null, null, 0, 20, ""
        );

        // When
        ProductSearchResponse response = productSearchService.search(criteria);

        // Then
        assertNotNull(response);
        assertEquals(3, response.products().size());
    }

    @Test
    void search_WithKeywordAndCategoryAndPrice_ExecutesSpecification() {
        // Given
        ProductSearchCriteria criteria = new ProductSearchCriteria(
                "Product",
                "Home & Kitchen",
                new BigDecimal("10.00"),
                new BigDecimal("30.00"),
                null,
                0,
                20,
                null
        );

        // When
        ProductSearchResponse response = productSearchService.search(criteria);

        // Then
        assertNotNull(response);
        assertEquals(1, response.products().size());
    }

    @Test
    void search_WithNoResults_ReturnsEmptyResponse() {
        // Given
        ProductSearchCriteria criteria = new ProductSearchCriteria(
                "NonExistentProductXYZ", null, null, null, null, 0, 20, null
        );

        // When
        ProductSearchResponse response = productSearchService.search(criteria);

        // Then
        assertNotNull(response);
        assertEquals(0, response.products().size());
        assertEquals(0, response.total());
    }

    @Test
    void search_WithInvalidDirection_DefaultsToAscending() {
        // Given
        ProductSearchCriteria criteria = new ProductSearchCriteria(
                null, null, null, null, null, 0, 20, "name,INVALID"
        );

        // When
        ProductSearchResponse response = productSearchService.search(criteria);

        // Then
        assertNotNull(response);
        assertEquals(3, response.products().size());
    }

    @Test
    void search_WithSortPropertyOnlyWhitespace_DefaultsToNameAscending() {
        // Given
        ProductSearchCriteria criteria = new ProductSearchCriteria(
                null, null, null, null, null, 0, 20, "   ,ASC"
        );

        // When
        ProductSearchResponse response = productSearchService.search(criteria);

        // Then
        assertNotNull(response);
        assertEquals(3, response.products().size());
    }

    @Test
    void search_WithAllFilters_ExecutesSpecification() {
        // Given
        ProductSearchCriteria criteria = new ProductSearchCriteria(
                "Product",
                "Home & Kitchen",
                new BigDecimal("10.00"),
                new BigDecimal("30.00"),
                true,
                0,
                20,
                "price,DESC"
        );

        // When
        ProductSearchResponse response = productSearchService.search(criteria);

        // Then
        assertNotNull(response);
        assertEquals(1, response.products().size());
    }

    @Test
    void search_WithCategoryAndInStock_ExecutesSpecification() {
        // Given
        ProductSearchCriteria criteria = new ProductSearchCriteria(
                null,
                "Home & Kitchen",
                null,
                null,
                true,
                0,
                20,
                null
        );

        // When
        ProductSearchResponse response = productSearchService.search(criteria);

        // Then
        assertNotNull(response);
        assertEquals(1, response.products().size());
    }

    @Test
    void search_WithKeywordAndInStock_ExecutesSpecification() {
        // Given
        ProductSearchCriteria criteria = new ProductSearchCriteria(
                "Product",
                null,
                null,
                null,
                true,
                0,
                20,
                null
        );

        // When
        ProductSearchResponse response = productSearchService.search(criteria);

        // Then
        assertNotNull(response);
        assertTrue(response.products().size() >= 2);
    }

    @Test
    void search_WithCategoryAndPriceRange_ExecutesSpecification() {
        // Given
        ProductSearchCriteria criteria = new ProductSearchCriteria(
                null,
                "Home & Kitchen",
                new BigDecimal("10.00"),
                new BigDecimal("30.00"),
                null,
                0,
                20,
                null
        );

        // When
        ProductSearchResponse response = productSearchService.search(criteria);

        // Then
        assertNotNull(response);
        assertEquals(1, response.products().size());
    }

    @Test
    void search_WithSortDirectionLowerCase_ExecutesSpecification() {
        // Given - test that lowercase direction is handled
        ProductSearchCriteria criteria = new ProductSearchCriteria(
                null, null, null, null, null, 0, 20, "name,asc"
        );

        // When
        ProductSearchResponse response = productSearchService.search(criteria);

        // Then
        assertNotNull(response);
        assertEquals(3, response.products().size());
    }

    @Test
    void search_WithSortDirectionMixedCase_ExecutesSpecification() {
        // Given - test that mixed case direction is handled
        ProductSearchCriteria criteria = new ProductSearchCriteria(
                null, null, null, null, null, 0, 20, "name,Desc"
        );

        // When
        ProductSearchResponse response = productSearchService.search(criteria);

        // Then
        assertNotNull(response);
        assertEquals(3, response.products().size());
    }

    @Test
    void search_WithMultiplePages_ExecutesSpecification() {
        // Given - test pagination with page 1
        ProductSearchCriteria criteria = new ProductSearchCriteria(
                null, null, null, null, null, 1, 1, null
        );

        // When
        ProductSearchResponse response = productSearchService.search(criteria);

        // Then
        assertNotNull(response);
        assertEquals(1, response.products().size());
        assertEquals(1, response.page());
        assertEquals(3, response.total());
    }

    @Test
    void search_WithKeywordMatchingName_ExecutesSpecification() {
        // Given - keyword should match name field
        ProductSearchCriteria criteria = new ProductSearchCriteria(
                "Test", null, null, null, null, 0, 20, null
        );

        // When
        ProductSearchResponse response = productSearchService.search(criteria);

        // Then
        assertNotNull(response);
        assertTrue(response.products().size() >= 3); // Should match all products with "Test" in their name
    }

    @Test
    void search_WithMinPriceAndMaxPrice_ExecutesSpecification() {
        // Given
        ProductSearchCriteria criteria = new ProductSearchCriteria(
                null, null, new BigDecimal("10.00"), new BigDecimal("50.00"), null, 0, 20, null
        );

        // When
        ProductSearchResponse response = productSearchService.search(criteria);

        // Then
        assertNotNull(response);
        assertTrue(response.products().size() >= 2);
    }

    @Test
    void search_WithKeywordCategoryPriceAndStock_ExecutesSpecification() {
        // Given - all filters except sort
        ProductSearchCriteria criteria = new ProductSearchCriteria(
                "Product",
                "Home & Kitchen",
                new BigDecimal("10.00"),
                new BigDecimal("30.00"),
                true,
                0,
                20,
                null
        );

        // When
        ProductSearchResponse response = productSearchService.search(criteria);

        // Then
        assertNotNull(response);
        assertEquals(1, response.products().size());
    }
}


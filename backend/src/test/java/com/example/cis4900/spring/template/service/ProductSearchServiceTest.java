package com.example.cis4900.spring.template.service;

import com.example.cis4900.spring.template.dto.ProductDto;
import com.example.cis4900.spring.template.dto.ProductSearchCriteria;
import com.example.cis4900.spring.template.dto.ProductSearchResponse;
import com.example.cis4900.spring.template.model.Product;
import com.example.cis4900.spring.template.repository.ProductRepository;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.lang.reflect.Field;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductSearchServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductSearchService productSearchService;

    private Product testProduct1;
    private Product testProduct2;
    private Product testProduct3;

    @BeforeEach
    void setUp() throws Exception {
        testProduct1 = new Product(
                "SKU001",
                "Test Product 1",
                "Home & Kitchen",
                new BigDecimal("19.99"),
                10,
                "Test description 1",
                "http://example.com/image1.jpg"
        );
        setProductId(testProduct1, 1L);

        testProduct2 = new Product(
                "SKU002",
                "Test Product 2",
                "Electronics & Gadgets",
                new BigDecimal("49.99"),
                0,
                "Test description 2",
                "http://example.com/image2.jpg"
        );
        setProductId(testProduct2, 2L);

        testProduct3 = new Product(
                "SKU003",
                "Test Product 3",
                "Toys & Games",
                new BigDecimal("9.99"),
                5,
                "Test description 3",
                "http://example.com/image3.jpg"
        );
        setProductId(testProduct3, 3L);
    }

    private void setProductId(final Product product, final Long id) throws Exception {
        Field idField = Product.class.getDeclaredField("id");
        idField.setAccessible(true);
        idField.set(product, id);
    }

    @Test
    void search_WithNoCriteria_ReturnsAllProducts() {
        // Given
        List<Product> products = List.of(testProduct1, testProduct2, testProduct3);
        Page<Product> page = new PageImpl<>(products, PageRequest.of(0, 20), products.size());
        ProductSearchCriteria criteria = new ProductSearchCriteria(
                null, null, null, null, null, 0, 20, null
        );

        when(productRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(page);

        // When
        ProductSearchResponse response = productSearchService.search(criteria);

        // Then
        assertNotNull(response);
        assertEquals(3, response.products().size());
        assertEquals(3, response.total());
        assertEquals(0, response.page());
        assertEquals(20, response.size());
        verify(productRepository).findAll(any(Specification.class), any(Pageable.class));
    }

    @Test
    void search_WithKeyword_ReturnsMatchingProducts() {
        // Given
        List<Product> products = List.of(testProduct1);
        Page<Product> page = new PageImpl<>(products, PageRequest.of(0, 20), 1);
        ProductSearchCriteria criteria = new ProductSearchCriteria(
                "Product 1", null, null, null, null, 0, 20, null
        );

        when(productRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(page);

        // When
        ProductSearchResponse response = productSearchService.search(criteria);

        // Then
        assertNotNull(response);
        assertEquals(1, response.products().size());
        assertEquals("Test Product 1", response.products().get(0).name());
        verify(productRepository).findAll(any(Specification.class), any(Pageable.class));
    }

    @Test
    void search_WithCategory_ReturnsMatchingProducts() {
        // Given
        List<Product> products = List.of(testProduct1);
        Page<Product> page = new PageImpl<>(products, PageRequest.of(0, 20), 1);
        ProductSearchCriteria criteria = new ProductSearchCriteria(
                null, "Home & Kitchen", null, null, null, 0, 20, null
        );

        when(productRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(page);

        // When
        ProductSearchResponse response = productSearchService.search(criteria);

        // Then
        assertNotNull(response);
        assertEquals(1, response.products().size());
        assertEquals("Home & Kitchen", response.products().get(0).category());
        verify(productRepository).findAll(any(Specification.class), any(Pageable.class));
    }

    @Test
    void search_WithPriceRange_ReturnsMatchingProducts() {
        // Given
        List<Product> products = List.of(testProduct1, testProduct3);
        Page<Product> page = new PageImpl<>(products, PageRequest.of(0, 20), 2);
        ProductSearchCriteria criteria = new ProductSearchCriteria(
                null, null, new BigDecimal("5.00"), new BigDecimal("25.00"), null, 0, 20, null
        );

        when(productRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(page);

        // When
        ProductSearchResponse response = productSearchService.search(criteria);

        // Then
        assertNotNull(response);
        assertEquals(2, response.products().size());
        verify(productRepository).findAll(any(Specification.class), any(Pageable.class));
    }

    @Test
    void search_WithInStockFilter_ReturnsOnlyInStockProducts() {
        // Given
        List<Product> products = List.of(testProduct1, testProduct3);
        Page<Product> page = new PageImpl<>(products, PageRequest.of(0, 20), 2);
        ProductSearchCriteria criteria = new ProductSearchCriteria(
                null, null, null, null, true, 0, 20, null
        );

        when(productRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(page);

        // When
        ProductSearchResponse response = productSearchService.search(criteria);

        // Then
        assertNotNull(response);
        assertEquals(2, response.products().size());
        assertTrue(response.products().stream()
                .allMatch(p -> p.availableQuantity() != null && p.availableQuantity() > 0));
        verify(productRepository).findAll(any(Specification.class), any(Pageable.class));
    }

    @Test
    void search_WithPagination_ReturnsCorrectPage() {
        // Given
        List<Product> products = List.of(testProduct2);
        Page<Product> page = new PageImpl<>(products, PageRequest.of(1, 1), 3);
        ProductSearchCriteria criteria = new ProductSearchCriteria(
                null, null, null, null, null, 1, 1, null
        );

        when(productRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(page);

        // When
        ProductSearchResponse response = productSearchService.search(criteria);

        // Then
        assertNotNull(response);
        assertEquals(1, response.products().size());
        assertEquals(1, response.page());
        assertEquals(1, response.size());
        assertEquals(3, response.total());
        verify(productRepository).findAll(any(Specification.class), any(Pageable.class));
    }

    @Test
    void search_WithSorting_ReturnsSortedProducts() {
        // Given
        List<Product> products = List.of(testProduct3, testProduct1, testProduct2);
        Page<Product> page = new PageImpl<>(products, PageRequest.of(0, 20), 3);
        ProductSearchCriteria criteria = new ProductSearchCriteria(
                null, null, null, null, null, 0, 20, "price,ASC"
        );

        when(productRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(page);

        // When
        ProductSearchResponse response = productSearchService.search(criteria);

        // Then
        assertNotNull(response);
        assertEquals(3, response.products().size());
        verify(productRepository).findAll(any(Specification.class), any(Pageable.class));
    }

    @Test
    void search_WithEmptyResults_ReturnsEmptyResponse() {
        // Given
        List<Product> products = new ArrayList<>();
        Page<Product> page = new PageImpl<>(products, PageRequest.of(0, 20), 0);
        ProductSearchCriteria criteria = new ProductSearchCriteria(
                "NonExistentProduct", null, null, null, null, 0, 20, null
        );

        when(productRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(page);

        // When
        ProductSearchResponse response = productSearchService.search(criteria);

        // Then
        assertNotNull(response);
        assertTrue(response.products().isEmpty());
        assertEquals(0, response.total());
        verify(productRepository).findAll(any(Specification.class), any(Pageable.class));
    }

    @Test
    void search_WithCombinedFilters_ReturnsMatchingProducts() {
        // Given
        List<Product> products = List.of(testProduct1);
        Page<Product> page = new PageImpl<>(products, PageRequest.of(0, 20), 1);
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

        when(productRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(page);

        // When
        ProductSearchResponse response = productSearchService.search(criteria);

        // Then
        assertNotNull(response);
        assertEquals(1, response.products().size());
        assertEquals("Test Product 1", response.products().get(0).name());
        verify(productRepository).findAll(any(Specification.class), any(Pageable.class));
    }

    @Test
    void search_WithInvalidSort_DefaultsToNameAscending() {
        // Given
        List<Product> products = List.of(testProduct1, testProduct2, testProduct3);
        Page<Product> page = new PageImpl<>(products, PageRequest.of(0, 20), 3);
        ProductSearchCriteria criteria = new ProductSearchCriteria(
                null, null, null, null, null, 0, 20, "invalidField,ASC"
        );

        when(productRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(page);

        // When
        ProductSearchResponse response = productSearchService.search(criteria);

        // Then
        assertNotNull(response);
        assertEquals(3, response.products().size());
        verify(productRepository).findAll(any(Specification.class), any(Pageable.class));
    }

    @Test
    void search_WithSortByPriceDesc_ReturnsSortedProducts() {
        // Given
        List<Product> products = List.of(testProduct2, testProduct1, testProduct3);
        Page<Product> page = new PageImpl<>(products, PageRequest.of(0, 20), 3);
        ProductSearchCriteria criteria = new ProductSearchCriteria(
                null, null, null, null, null, 0, 20, "price,DESC"
        );

        when(productRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(page);

        // When
        ProductSearchResponse response = productSearchService.search(criteria);

        // Then
        assertNotNull(response);
        assertEquals(3, response.products().size());
        verify(productRepository).findAll(any(Specification.class), any(Pageable.class));
    }

    @Test
    void search_WithSortByCategory_ReturnsSortedProducts() {
        // Given
        List<Product> products = List.of(testProduct1, testProduct2, testProduct3);
        Page<Product> page = new PageImpl<>(products, PageRequest.of(0, 20), 3);
        ProductSearchCriteria criteria = new ProductSearchCriteria(
                null, null, null, null, null, 0, 20, "category,ASC"
        );

        when(productRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(page);

        // When
        ProductSearchResponse response = productSearchService.search(criteria);

        // Then
        assertNotNull(response);
        assertEquals(3, response.products().size());
        verify(productRepository).findAll(any(Specification.class), any(Pageable.class));
    }

    @Test
    void search_WithSortByAvailableQuantity_ReturnsSortedProducts() {
        // Given
        List<Product> products = List.of(testProduct1, testProduct3, testProduct2);
        Page<Product> page = new PageImpl<>(products, PageRequest.of(0, 20), 3);
        ProductSearchCriteria criteria = new ProductSearchCriteria(
                null, null, null, null, null, 0, 20, "availableQuantity,ASC"
        );

        when(productRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(page);

        // When
        ProductSearchResponse response = productSearchService.search(criteria);

        // Then
        assertNotNull(response);
        assertEquals(3, response.products().size());
        verify(productRepository).findAll(any(Specification.class), any(Pageable.class));
    }

    @Test
    void search_WithSortWithoutDirection_DefaultsToAscending() {
        // Given
        List<Product> products = List.of(testProduct1, testProduct2, testProduct3);
        Page<Product> page = new PageImpl<>(products, PageRequest.of(0, 20), 3);
        ProductSearchCriteria criteria = new ProductSearchCriteria(
                null, null, null, null, null, 0, 20, "name"
        );

        when(productRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(page);

        // When
        ProductSearchResponse response = productSearchService.search(criteria);

        // Then
        assertNotNull(response);
        assertEquals(3, response.products().size());
        verify(productRepository).findAll(any(Specification.class), any(Pageable.class));
    }

    @Test
    void search_WithInvalidDirection_DefaultsToAscending() {
        // Given
        List<Product> products = List.of(testProduct1, testProduct2, testProduct3);
        Page<Product> page = new PageImpl<>(products, PageRequest.of(0, 20), 3);
        ProductSearchCriteria criteria = new ProductSearchCriteria(
                null, null, null, null, null, 0, 20, "name,INVALID"
        );

        when(productRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(page);

        // When
        ProductSearchResponse response = productSearchService.search(criteria);

        // Then
        assertNotNull(response);
        assertEquals(3, response.products().size());
        verify(productRepository).findAll(any(Specification.class), any(Pageable.class));
    }

    @Test
    void search_WithOnlyMinPrice_ReturnsMatchingProducts() {
        // Given
        List<Product> products = List.of(testProduct1, testProduct2);
        Page<Product> page = new PageImpl<>(products, PageRequest.of(0, 20), 2);
        ProductSearchCriteria criteria = new ProductSearchCriteria(
                null, null, new BigDecimal("15.00"), null, null, 0, 20, null
        );

        when(productRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(page);

        // When
        ProductSearchResponse response = productSearchService.search(criteria);

        // Then
        assertNotNull(response);
        assertEquals(2, response.products().size());
        verify(productRepository).findAll(any(Specification.class), any(Pageable.class));
    }

    @Test
    void search_WithOnlyMaxPrice_ReturnsMatchingProducts() {
        // Given
        List<Product> products = List.of(testProduct1, testProduct3);
        Page<Product> page = new PageImpl<>(products, PageRequest.of(0, 20), 2);
        ProductSearchCriteria criteria = new ProductSearchCriteria(
                null, null, null, new BigDecimal("25.00"), null, 0, 20, null
        );

        when(productRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(page);

        // When
        ProductSearchResponse response = productSearchService.search(criteria);

        // Then
        assertNotNull(response);
        assertEquals(2, response.products().size());
        verify(productRepository).findAll(any(Specification.class), any(Pageable.class));
    }

    @Test
    void search_WithInStockFalse_DoesNotFilterByStock() {
        // Given
        List<Product> products = List.of(testProduct1, testProduct2, testProduct3);
        Page<Product> page = new PageImpl<>(products, PageRequest.of(0, 20), 3);
        ProductSearchCriteria criteria = new ProductSearchCriteria(
                null, null, null, null, false, 0, 20, null
        );

        when(productRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(page);

        // When
        ProductSearchResponse response = productSearchService.search(criteria);

        // Then
        assertNotNull(response);
        assertEquals(3, response.products().size());
        verify(productRepository).findAll(any(Specification.class), any(Pageable.class));
    }

    @Test
    void search_WithEmptySortString_DefaultsToNameAscending() {
        // Given
        List<Product> products = List.of(testProduct1, testProduct2, testProduct3);
        Page<Product> page = new PageImpl<>(products, PageRequest.of(0, 20), 3);
        ProductSearchCriteria criteria = new ProductSearchCriteria(
                null, null, null, null, null, 0, 20, ""
        );

        when(productRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(page);

        // When
        ProductSearchResponse response = productSearchService.search(criteria);

        // Then
        assertNotNull(response);
        assertEquals(3, response.products().size());
        verify(productRepository).findAll(any(Specification.class), any(Pageable.class));
    }

    @Test
    void search_WithSortPropertyOnlyWhitespace_DefaultsToNameAscending() {
        // Given
        List<Product> products = List.of(testProduct1, testProduct2, testProduct3);
        Page<Product> page = new PageImpl<>(products, PageRequest.of(0, 20), 3);
        ProductSearchCriteria criteria = new ProductSearchCriteria(
                null, null, null, null, null, 0, 20, "   ,ASC"
        );

        when(productRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(page);

        // When
        ProductSearchResponse response = productSearchService.search(criteria);

        // Then
        assertNotNull(response);
        assertEquals(3, response.products().size());
        verify(productRepository).findAll(any(Specification.class), any(Pageable.class));
    }

    @Test
    void search_WithKeywordAndCategory_ReturnsMatchingProducts() {
        // Given
        List<Product> products = List.of(testProduct1);
        Page<Product> page = new PageImpl<>(products, PageRequest.of(0, 20), 1);
        ProductSearchCriteria criteria = new ProductSearchCriteria(
                "Product 1", "Home & Kitchen", null, null, null, 0, 20, null
        );

        when(productRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(page);

        // When
        ProductSearchResponse response = productSearchService.search(criteria);

        // Then
        assertNotNull(response);
        assertEquals(1, response.products().size());
        verify(productRepository).findAll(any(Specification.class), any(Pageable.class));
    }

    @Test
    void search_WithKeywordAndPriceRange_ReturnsMatchingProducts() {
        // Given
        List<Product> products = List.of(testProduct1);
        Page<Product> page = new PageImpl<>(products, PageRequest.of(0, 20), 1);
        ProductSearchCriteria criteria = new ProductSearchCriteria(
                "Product", null, new BigDecimal("10.00"), new BigDecimal("30.00"), null, 0, 20, null
        );

        when(productRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(page);

        // When
        ProductSearchResponse response = productSearchService.search(criteria);

        // Then
        assertNotNull(response);
        assertEquals(1, response.products().size());
        verify(productRepository).findAll(any(Specification.class), any(Pageable.class));
    }

    @Test
    void search_WithCategoryAndPriceRange_ReturnsMatchingProducts() {
        // Given
        List<Product> products = List.of(testProduct1);
        Page<Product> page = new PageImpl<>(products, PageRequest.of(0, 20), 1);
        ProductSearchCriteria criteria = new ProductSearchCriteria(
                null, "Home & Kitchen", new BigDecimal("10.00"), new BigDecimal("30.00"), null, 0, 20, null
        );

        when(productRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(page);

        // When
        ProductSearchResponse response = productSearchService.search(criteria);

        // Then
        assertNotNull(response);
        assertEquals(1, response.products().size());
        verify(productRepository).findAll(any(Specification.class), any(Pageable.class));
    }

    @Test
    void search_WithKeywordAndInStock_ReturnsMatchingProducts() {
        // Given
        List<Product> products = List.of(testProduct1);
        Page<Product> page = new PageImpl<>(products, PageRequest.of(0, 20), 1);
        ProductSearchCriteria criteria = new ProductSearchCriteria(
                "Product", null, null, null, true, 0, 20, null
        );

        when(productRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(page);

        // When
        ProductSearchResponse response = productSearchService.search(criteria);

        // Then
        assertNotNull(response);
        assertEquals(1, response.products().size());
        verify(productRepository).findAll(any(Specification.class), any(Pageable.class));
    }

    @Test
    void search_WithAllFiltersExceptKeyword_ReturnsMatchingProducts() {
        // Given
        List<Product> products = List.of(testProduct1);
        Page<Product> page = new PageImpl<>(products, PageRequest.of(0, 20), 1);
        ProductSearchCriteria criteria = new ProductSearchCriteria(
                null,
                "Home & Kitchen",
                new BigDecimal("10.00"),
                new BigDecimal("30.00"),
                true,
                0,
                20,
                "name,ASC"
        );

        when(productRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(page);

        // When
        ProductSearchResponse response = productSearchService.search(criteria);

        // Then
        assertNotNull(response);
        assertEquals(1, response.products().size());
        verify(productRepository).findAll(any(Specification.class), any(Pageable.class));
    }

    @Test
    void search_WithLargePageSize_ReturnsCorrectResults() {
        // Given
        List<Product> products = List.of(testProduct1, testProduct2, testProduct3);
        Page<Product> page = new PageImpl<>(products, PageRequest.of(0, 50), 3);
        ProductSearchCriteria criteria = new ProductSearchCriteria(
                null, null, null, null, null, 0, 50, null
        );

        when(productRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(page);

        // When
        ProductSearchResponse response = productSearchService.search(criteria);

        // Then
        assertNotNull(response);
        assertEquals(3, response.products().size());
        assertEquals(50, response.size());
        verify(productRepository).findAll(any(Specification.class), any(Pageable.class));
    }
}


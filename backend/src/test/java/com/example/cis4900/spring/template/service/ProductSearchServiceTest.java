package com.example.cis4900.spring.template.service;

import com.example.cis4900.spring.template.dto.ProductDto;
import com.example.cis4900.spring.template.dto.ProductSearchCriteria;
import com.example.cis4900.spring.template.dto.ProductSearchResponse;
import com.example.cis4900.spring.template.model.Product;
import com.example.cis4900.spring.template.repository.ProductRepository;
import com.example.cis4900.spring.template.service.TrendingInsightsService;
import com.example.cis4900.spring.template.service.TrendingSnapshot;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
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
import static org.mockito.Mockito.lenient;

@ExtendWith(MockitoExtension.class)
@SuppressWarnings("unchecked")
class ProductSearchServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private TrendingInsightsService trendingInsightsService;

    @InjectMocks
    private ProductSearchService productSearchService;

    private Product testProduct1;
    private Product testProduct2;
    private Product testProduct3;

    @BeforeEach
    void setUp() throws Exception {
        // Mock TrendingInsightsService to return an empty snapshot
        TrendingSnapshot emptySnapshot = new TrendingSnapshot(Map.of(), List.of(), List.of(), Instant.now());
        lenient().when(trendingInsightsService.getSnapshot()).thenReturn(emptySnapshot);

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
        setProductId(testProduct1, 1L);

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
        setProductId(testProduct2, 2L);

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
        setProductId(testProduct3, 3L);
    }

    private void setProductId(final Product product, final Long id) throws Exception {
        Field idField = Product.class.getDeclaredField("id");
        idField.setAccessible(true);
        idField.set(product, id);
    }

    @Test
    void search_WithNoCriteria_ReturnsAllProducts() {
        List<Product> products = List.of(testProduct1, testProduct2, testProduct3);
        Page<Product> page = new PageImpl<>(products, PageRequest.of(0, 20), products.size());
        ProductSearchCriteria criteria = new ProductSearchCriteria(
                null, null, null, null, null, null, 0, 20, null
        );

        when(productRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(page);

        ProductSearchResponse response = productSearchService.search(criteria);

        assertNotNull(response);
        assertEquals(3, response.products().size());
        assertEquals(3, response.total());
        verify(productRepository).findAll(any(Specification.class), any(Pageable.class));
    }

    @Test
    void search_WithKeyword_ReturnsMatchingProducts() {
        List<Product> products = List.of(testProduct1);
        Page<Product> page = new PageImpl<>(products, PageRequest.of(0, 20), 1);
        ProductSearchCriteria criteria = new ProductSearchCriteria(
                "Product 1", null, null, null, null, null, 0, 20, null
        );

        when(productRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(page);

        ProductSearchResponse response = productSearchService.search(criteria);

        assertNotNull(response);
        assertEquals(1, response.products().size());
        assertEquals("Test Product 1", response.products().get(0).name());
        verify(productRepository).findAll(any(Specification.class), any(Pageable.class));
    }

    @Test
    void search_WithCategory_ReturnsMatchingProducts() {
        List<Product> products = List.of(testProduct1);
        Page<Product> page = new PageImpl<>(products, PageRequest.of(0, 20), 1);
        ProductSearchCriteria criteria = new ProductSearchCriteria(
                null, "Home & Kitchen", null, null, null, null, 0, 20, null
        );

        when(productRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(page);

        ProductSearchResponse response = productSearchService.search(criteria);

        assertNotNull(response);
        assertEquals(1, response.products().size());
        assertEquals("Home & Kitchen", response.products().get(0).category());
        verify(productRepository).findAll(any(Specification.class), any(Pageable.class));
    }

    @Test
    void search_WithCountry_ReturnsMatchingProducts() {
        List<Product> products = List.of(testProduct1);
        Page<Product> page = new PageImpl<>(products, PageRequest.of(0, 20), 1);
        ProductSearchCriteria criteria = new ProductSearchCriteria(
                null, null, "United Kingdom", null, null, null, 0, 20, null
        );

        when(productRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(page);

        ProductSearchResponse response = productSearchService.search(criteria);

        assertNotNull(response);
        assertEquals(1, response.products().size());
        verify(productRepository).findAll(any(Specification.class), any(Pageable.class));
    }

    @Test
    void search_WithPriceRange_ReturnsMatchingProducts() {
        List<Product> products = List.of(testProduct1, testProduct3);
        Page<Product> page = new PageImpl<>(products, PageRequest.of(0, 20), 2);
        ProductSearchCriteria criteria = new ProductSearchCriteria(
                null, null, null, new BigDecimal("5.00"), new BigDecimal("25.00"), null, 0, 20, null
        );

        when(productRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(page);

        ProductSearchResponse response = productSearchService.search(criteria);

        assertNotNull(response);
        assertEquals(2, response.products().size());
        verify(productRepository).findAll(any(Specification.class), any(Pageable.class));
    }

    @Test
    void search_WithInStockFilter_ReturnsOnlyInStockProducts() {
        List<Product> products = List.of(testProduct1, testProduct3);
        Page<Product> page = new PageImpl<>(products, PageRequest.of(0, 20), 2);
        ProductSearchCriteria criteria = new ProductSearchCriteria(
                null, null, null, null, null, true, 0, 20, null
        );

        when(productRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(page);

        ProductSearchResponse response = productSearchService.search(criteria);

        assertNotNull(response);
        assertEquals(2, response.products().size());
        assertTrue(response.products().stream()
                .allMatch(p -> p.availableQuantity() != null && p.availableQuantity() > 0));
        verify(productRepository).findAll(any(Specification.class), any(Pageable.class));
    }

    @Test
    void search_WithCombinedFilters_ReturnsMatchingProducts() {
        List<Product> products = List.of(testProduct1);
        Page<Product> page = new PageImpl<>(products, PageRequest.of(0, 20), 1);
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

        when(productRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(page);

        ProductSearchResponse response = productSearchService.search(criteria);

        assertNotNull(response);
        assertEquals(1, response.products().size());
        assertEquals("Test Product 1", response.products().get(0).name());
        verify(productRepository).findAll(any(Specification.class), any(Pageable.class));
    }

    @Test
    void search_WithEmptyResults_ReturnsEmptyResponse() {
        List<Product> products = new ArrayList<>();
        Page<Product> page = new PageImpl<>(products, PageRequest.of(0, 20), 0);
        ProductSearchCriteria criteria = new ProductSearchCriteria(
                "NonExistentProduct", null, null, null, null, null, 0, 20, null
        );

        when(productRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(page);

        ProductSearchResponse response = productSearchService.search(criteria);

        assertNotNull(response);
        assertTrue(response.products().isEmpty());
        assertEquals(0, response.total());
        verify(productRepository).findAll(any(Specification.class), any(Pageable.class));
    }

    @Test
    void getPriceDistribution_WithEmptyCategory_ReturnsEmptyList() {
        when(productRepository.findPricesByCategory("EmptyCategory")).thenReturn(List.of());

        List<com.example.cis4900.spring.template.dto.PriceDistributionDto> result = productSearchService.getPriceDistribution("EmptyCategory");

        assertTrue(result.isEmpty());
        verify(productRepository).findPricesByCategory("EmptyCategory");
    }

    @Test
    void getPriceDistribution_WithSinglePrice_ReturnsSingleBin() {
        when(productRepository.findPricesByCategory("Single")).thenReturn(List.of(new BigDecimal("10.00")));

        List<com.example.cis4900.spring.template.dto.PriceDistributionDto> result = productSearchService.getPriceDistribution("Single");

        assertEquals(1, result.size());
        assertEquals(0, result.get(0).rangeStart().compareTo(new BigDecimal("10.00")));
        assertEquals(0, result.get(0).rangeEnd().compareTo(new BigDecimal("10.00")));
        assertEquals(1, result.get(0).count());
    }

    @Test
    void getPriceDistribution_WithMultiplePrices_ReturnsCorrectBins() {
        // Min 10, Max 110. Range 100. Bin size 10.
        // Bins: 10-20, 20-30, ..., 100-110
        List<BigDecimal> prices = List.of(
                new BigDecimal("10.00"), // Bin 0
                new BigDecimal("15.00"), // Bin 0
                new BigDecimal("25.00"), // Bin 1
                new BigDecimal("110.00") // Bin 9 (last bin includes max)
        );
        when(productRepository.findPricesByCategory("Multiple")).thenReturn(prices);

        List<com.example.cis4900.spring.template.dto.PriceDistributionDto> result = productSearchService.getPriceDistribution("Multiple");

        assertEquals(10, result.size());
        assertEquals(2, result.get(0).count()); // 10, 15
        assertEquals(1, result.get(1).count()); // 25
        assertEquals(1, result.get(9).count()); // 110
    }
}
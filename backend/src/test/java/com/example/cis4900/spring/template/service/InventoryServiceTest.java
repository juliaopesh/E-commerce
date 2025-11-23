package com.example.cis4900.spring.template.service;

import com.example.cis4900.spring.template.dto.CategoryTotalDto;
import com.example.cis4900.spring.template.dto.InventorySummaryResponse;
import com.example.cis4900.spring.template.dto.ProductInventoryDto;
import com.example.cis4900.spring.template.model.Product;
import com.example.cis4900.spring.template.repository.ProductRepository;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.lang.reflect.Field;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.LoggerContext;
import org.slf4j.LoggerFactory;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.never;

@ExtendWith(MockitoExtension.class)
class InventoryServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private InventoryService inventoryService;

    private Product product1;
    private Product product2;
    private Product product3;
    private Product product4;
    private Product productWithNullCategory;
    private Product productWithNullQuantity;
    private Product productWithZeroStock;

    @BeforeEach
    void setUp() throws Exception {
        // Enable debug logging
        LoggerContext loggerContext = (LoggerContext) LoggerFactory.getILoggerFactory();
        Logger logger = loggerContext.getLogger("com.example.cis4900.spring.template.service.InventoryService");
        logger.setLevel(Level.DEBUG);

        product1 = new Product(
                "SKU001",
                "Product 1",
                "Home & Kitchen",
                new BigDecimal("19.99"),
                100,
                "Description 1",
                "http://example.com/image1.jpg",
                "Unknown"
        );
        setProductId(product1, 1L);

        product2 = new Product(
                "SKU002",
                "Product 2",
                "Home & Kitchen",
                new BigDecimal("29.99"),
                75,
                "Description 2",
                "http://example.com/image2.jpg",
                "Unknown"
        );
        setProductId(product2, 2L);

        product3 = new Product(
                "SKU003",
                "Product 3",
                "Electronics & Gadgets",
                new BigDecimal("49.99"),
                50,
                "Description 3",
                "http://example.com/image3.jpg",
                "Unknown"
        );
        setProductId(product3, 3L);

        product4 = new Product(
                "SKU004",
                "Product 4",
                "Toys & Games",
                new BigDecimal("9.99"),
                0, // Zero stock
                "Description 4",
                "http://example.com/image4.jpg",
                "Unknown"
        );
        setProductId(product4, 4L);

        productWithNullCategory = new Product(
                "SKU005",
                "Product 5",
                null,
                new BigDecimal("15.99"),
                25,
                "Description 5",
                "http://example.com/image5.jpg",
                "Unknown"
        );
        setProductId(productWithNullCategory, 5L);

        productWithNullQuantity = new Product(
                "SKU006",
                "Product 6",
                "Home & Kitchen",
                new BigDecimal("12.99"),
                null,
                "Description 6",
                "http://example.com/image6.jpg",
                "Unknown"
        );
        setProductId(productWithNullQuantity, 6L);

        productWithZeroStock = new Product(
                "SKU007",
                "Product 7",
                "Electronics & Gadgets",
                new BigDecimal("39.99"),
                0,
                "Description 7",
                "http://example.com/image7.jpg",
                "Unknown"
        );
        setProductId(productWithZeroStock, 7L);
    }

    private void setProductId(final Product product, final Long id) throws Exception {
        Field idField = Product.class.getDeclaredField("id");
        idField.setAccessible(true);
        idField.set(product, id);
    }

    @Test
    void getInventorySummary_WithNormalDataset_ReturnsCorrectTotals() {
        // Given
        List<Product> products = List.of(product1, product2, product3);
        when(productRepository.findAll()).thenReturn(products);

        // When
        InventorySummaryResponse response = inventoryService.getInventorySummary();

        // Then
        assertNotNull(response);
        assertEquals(3, response.products().size());
        assertEquals(2, response.categoryTotals().size());
        assertEquals(3, response.overallSummary().totalProducts());
        assertEquals(225, response.overallSummary().totalQuantity()); // 100 + 75 + 50
        assertEquals(2, response.overallSummary().categoriesCount());
        verify(productRepository).findAll();
    }

    @Test
    void getInventorySummary_WithZeroStockProducts_IncludesZeroStockProducts() {
        // Given
        List<Product> products = List.of(product1, product4);
        when(productRepository.findAll()).thenReturn(products);

        // When
        InventorySummaryResponse response = inventoryService.getInventorySummary();

        // Then
        assertNotNull(response);
        assertEquals(2, response.products().size());
        assertTrue(response.products().stream()
                .anyMatch(p -> p.quantity() == 0));
        assertEquals(100, response.overallSummary().totalQuantity()); // Only product1 has quantity
        verify(productRepository).findAll();
    }

    @Test
    void getInventorySummary_WithEmptyInventory_ReturnsEmptyStructure() {
        // Given
        List<Product> products = new ArrayList<>();
        when(productRepository.findAll()).thenReturn(products);

        // When
        InventorySummaryResponse response = inventoryService.getInventorySummary();

        // Then
        assertNotNull(response);
        assertTrue(response.products().isEmpty());
        assertTrue(response.categoryTotals().isEmpty());
        assertEquals(0, response.overallSummary().totalProducts());
        assertEquals(0, response.overallSummary().totalQuantity());
        assertEquals(0, response.overallSummary().categoriesCount());
        verify(productRepository).findAll();
    }

    @Test
    void getInventorySummary_WithNullCategory_HandlesGracefully() {
        // Given
        List<Product> products = List.of(productWithNullCategory);
        when(productRepository.findAll()).thenReturn(products);

        // When
        InventorySummaryResponse response = inventoryService.getInventorySummary();

        // Then
        assertNotNull(response);
        assertEquals(1, response.products().size());
        assertEquals("Uncategorized", response.products().get(0).category());
        assertEquals(1, response.categoryTotals().size());
        assertEquals("Uncategorized", response.categoryTotals().get(0).category());
        verify(productRepository).findAll();
    }

    @Test
    void getInventorySummary_WithNullQuantity_HandlesAsZero() {
        // Given
        List<Product> products = List.of(productWithNullQuantity);
        when(productRepository.findAll()).thenReturn(products);

        // When
        InventorySummaryResponse response = inventoryService.getInventorySummary();

        // Then
        assertNotNull(response);
        assertEquals(1, response.products().size());
        assertEquals(0, response.products().get(0).quantity());
        assertEquals(0, response.overallSummary().totalQuantity());
        verify(productRepository).findAll();
    }

    @Test
    void getInventorySummary_WithMultipleCategories_ComputesCategoryTotalsCorrectly() {
        // Given
        List<Product> products = List.of(product1, product2, product3, product4);
        when(productRepository.findAll()).thenReturn(products);

        // When
        InventorySummaryResponse response = inventoryService.getInventorySummary();

        // Then
        assertNotNull(response);
        assertEquals(3, response.categoryTotals().size());

        // Find Home & Kitchen category
        CategoryTotalDto homeKitchen = response.categoryTotals().stream()
                .filter(c -> "Home & Kitchen".equals(c.category()))
                .findFirst()
                .orElse(null);
        assertNotNull(homeKitchen);
        assertEquals(175, homeKitchen.totalQuantity()); // 100 + 75
        assertEquals(2, homeKitchen.productCount());

        // Find Electronics category
        CategoryTotalDto electronics = response.categoryTotals().stream()
                .filter(c -> "Electronics & Gadgets".equals(c.category()))
                .findFirst()
                .orElse(null);
        assertNotNull(electronics);
        assertEquals(50, electronics.totalQuantity());
        assertEquals(1, electronics.productCount());

        // Find Toys & Games category
        CategoryTotalDto toys = response.categoryTotals().stream()
                .filter(c -> "Toys & Games".equals(c.category()))
                .findFirst()
                .orElse(null);
        assertNotNull(toys);
        assertEquals(0, toys.totalQuantity());
        assertEquals(1, toys.productCount());

        verify(productRepository).findAll();
    }

    @Test
    void getInventorySummary_WithEmptyCategory_HandlesAsUncategorized() {
        // Given
        Product productWithEmptyCategory = new Product(
                "SKU008",
                "Product 8",
                "",
                new BigDecimal("19.99"),
                30,
                "Description 8",
                "http://example.com/image8.jpg",
                "Unknown"
        );
        try {
            setProductId(productWithEmptyCategory, 8L);
        } catch (Exception e) {
            // Ignore
        }

        List<Product> products = List.of(productWithEmptyCategory);
        when(productRepository.findAll()).thenReturn(products);

        // When
        InventorySummaryResponse response = inventoryService.getInventorySummary();

        // Then
        assertNotNull(response);
        assertEquals(1, response.products().size());
        assertEquals("Uncategorized", response.products().get(0).category());
        assertEquals(1, response.categoryTotals().size());
        assertEquals("Uncategorized", response.categoryTotals().get(0).category());
        verify(productRepository).findAll();
    }

    @Test
    void getInventorySummary_WithMixedNullAndValidCategories_GroupsCorrectly() {
        // Given
        List<Product> products = List.of(product1, productWithNullCategory, product2);
        when(productRepository.findAll()).thenReturn(products);

        // When
        InventorySummaryResponse response = inventoryService.getInventorySummary();

        // Then
        assertNotNull(response);
        assertEquals(3, response.products().size());
        assertEquals(2, response.categoryTotals().size());

        // Home & Kitchen should have 2 products
        CategoryTotalDto homeKitchen = response.categoryTotals().stream()
                .filter(c -> "Home & Kitchen".equals(c.category()))
                .findFirst()
                .orElse(null);
        assertNotNull(homeKitchen);
        assertEquals(175, homeKitchen.totalQuantity()); // 100 + 75
        assertEquals(2, homeKitchen.productCount());

        // Uncategorized should have 1 product
        CategoryTotalDto uncategorized = response.categoryTotals().stream()
                .filter(c -> "Uncategorized".equals(c.category()))
                .findFirst()
                .orElse(null);
        assertNotNull(uncategorized);
        assertEquals(25, uncategorized.totalQuantity());
        assertEquals(1, uncategorized.productCount());

        verify(productRepository).findAll();
    }

    @Test
    void getInventorySummary_WithAllZeroStock_ReturnsZeroTotals() {
        // Given
        List<Product> products = List.of(product4, productWithZeroStock);
        when(productRepository.findAll()).thenReturn(products);

        // When
        InventorySummaryResponse response = inventoryService.getInventorySummary();

        // Then
        assertNotNull(response);
        assertEquals(2, response.products().size());
        assertEquals(0, response.overallSummary().totalQuantity());
        assertTrue(response.products().stream()
                .allMatch(p -> p.quantity() == 0));
        verify(productRepository).findAll();
    }

    @Test
    void getInventorySummary_WithNullQuantityInCategory_HandlesCorrectly() {
        // Given
        List<Product> products = List.of(product1, productWithNullQuantity);
        when(productRepository.findAll()).thenReturn(products);

        // When
        InventorySummaryResponse response = inventoryService.getInventorySummary();

        // Then
        assertNotNull(response);
        assertEquals(2, response.products().size());
        CategoryTotalDto homeKitchen = response.categoryTotals().stream()
                .filter(c -> "Home & Kitchen".equals(c.category()))
                .findFirst()
                .orElse(null);
        assertNotNull(homeKitchen);
        assertEquals(100, homeKitchen.totalQuantity()); // Only product1 contributes
        assertEquals(2, homeKitchen.productCount()); // Both products counted
        verify(productRepository).findAll();
    }

    @Test
    void updateQuantity_WithValidPayload_UpdatesProduct() {
        // Given
        when(productRepository.findById(1L)).thenReturn(Optional.of(product1));
        when(productRepository.save(product1)).thenReturn(product1);

        // When
        ProductInventoryDto dto = inventoryService.updateQuantity(1L, 42);

        // Then
        assertNotNull(dto);
        assertEquals(42, dto.quantity());
        assertEquals(42, product1.getAvailableQuantity());
        verify(productRepository).findById(1L);
        verify(productRepository).save(product1);
    }

    @Test
    void updateQuantity_WithNegativeValue_ThrowsBadRequest() {
        // When / Then
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> inventoryService.updateQuantity(1L, -1));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        verify(productRepository, never()).save(product1);
    }

    @Test
    void getInventorySummary_ValidatesProductInventoryDtoFields() {
        // Given
        List<Product> products = List.of(product1);
        when(productRepository.findAll()).thenReturn(products);

        // When
        InventorySummaryResponse response = inventoryService.getInventorySummary();

        // Then
        assertNotNull(response);
        assertEquals(1, response.products().size());
        ProductInventoryDto dto = response.products().get(0);
        assertEquals(1L, dto.id());
        assertEquals("SKU001", dto.sku());
        assertEquals("Product 1", dto.name());
        assertEquals("Home & Kitchen", dto.category());
        assertEquals(100, dto.quantity());
        verify(productRepository).findAll();
    }

    @Test
    void getInventorySummary_ValidatesCategoryTotalDtoFields() {
        // Given
        List<Product> products = List.of(product1, product2);
        when(productRepository.findAll()).thenReturn(products);

        // When
        InventorySummaryResponse response = inventoryService.getInventorySummary();

        // Then
        assertNotNull(response);
        assertEquals(1, response.categoryTotals().size());
        CategoryTotalDto categoryTotal = response.categoryTotals().get(0);
        assertEquals("Home & Kitchen", categoryTotal.category());
        assertEquals(175, categoryTotal.totalQuantity());
        assertEquals(2, categoryTotal.productCount());
        verify(productRepository).findAll();
    }

    @Test
    void getInventorySummary_ValidatesOverallSummaryFields() {
        // Given
        List<Product> products = List.of(product1, product2, product3);
        when(productRepository.findAll()).thenReturn(products);

        // When
        InventorySummaryResponse response = inventoryService.getInventorySummary();

        // Then
        assertNotNull(response);
        InventorySummaryResponse.InventorySummary summary = response.overallSummary();
        assertNotNull(summary);
        assertEquals(3, summary.totalProducts());
        assertEquals(225, summary.totalQuantity());
        assertEquals(2, summary.categoriesCount());
        verify(productRepository).findAll();
    }

    @Test
    void getInventorySummary_WithLargeDataset_HandlesPerformance() {
        // Given - Simulate large dataset
        List<Product> products = new ArrayList<>();
        for (int i = 1; i <= 1000; i++) {
            Product product = new Product(
                    "SKU" + String.format("%04d", i),
                    "Product " + i,
                    "Category " + (i % 10),
                    new BigDecimal("19.99"),
                    i * 10,
                    "Description " + i,
                    "http://example.com/image" + i + ".jpg",
                    "Unknown"
            );
            try {
                setProductId(product, (long) i);
            } catch (Exception e) {
                // Ignore
            }
            products.add(product);
        }
        when(productRepository.findAll()).thenReturn(products);

        // When
        long startTime = System.currentTimeMillis();
        InventorySummaryResponse response = inventoryService.getInventorySummary();
        long endTime = System.currentTimeMillis();

        // Then
        assertNotNull(response);
        assertEquals(1000, response.products().size());
        assertEquals(10, response.categoryTotals().size());
        assertEquals(1000, response.overallSummary().totalProducts());
        // Verify reasonable performance (should complete in under 1 second)
        assertTrue((endTime - startTime) < 1000, "Should complete in under 1 second");
        verify(productRepository).findAll();
    }

    @Test
    void getInventorySummary_WithUncategorizedProducts_SortsUncategorizedLast() {
        // Given
        List<Product> products = List.of(
                productWithNullCategory,
                product1,
                product3
        );
        when(productRepository.findAll()).thenReturn(products);

        // When
        InventorySummaryResponse response = inventoryService.getInventorySummary();

        // Then
        assertNotNull(response);
        assertEquals(3, response.categoryTotals().size());
        // Uncategorized should be last
        CategoryTotalDto lastCategory = response.categoryTotals().get(response.categoryTotals().size() - 1);
        assertEquals("Uncategorized", lastCategory.category());
        verify(productRepository).findAll();
    }

    @Test
    void getInventorySummary_WithSingleProduct_ReturnsCorrectStructure() {
        // Given
        List<Product> products = List.of(product1);
        when(productRepository.findAll()).thenReturn(products);

        // When
        InventorySummaryResponse response = inventoryService.getInventorySummary();

        // Then
        assertNotNull(response);
        assertEquals(1, response.products().size());
        assertEquals(1, response.categoryTotals().size());
        assertEquals(1, response.overallSummary().totalProducts());
        assertEquals(100, response.overallSummary().totalQuantity());
        assertEquals(1, response.overallSummary().categoriesCount());
        verify(productRepository).findAll();
    }

    @Test
    void getInventorySummary_WithProductsInSameCategory_AggregatesCorrectly() {
        // Given
        Product anotherHomeKitchen = new Product(
                "SKU009",
                "Product 9",
                "Home & Kitchen",
                new BigDecimal("39.99"),
                200,
                "Description 9",
                "http://example.com/image9.jpg",
                "Unknown"
        );
        try {
            setProductId(anotherHomeKitchen, 9L);
        } catch (Exception e) {
            // Ignore
        }

        List<Product> products = List.of(product1, product2, anotherHomeKitchen);
        when(productRepository.findAll()).thenReturn(products);

        // When
        InventorySummaryResponse response = inventoryService.getInventorySummary();

        // Then
        assertNotNull(response);
        assertEquals(1, response.categoryTotals().size());
        CategoryTotalDto homeKitchen = response.categoryTotals().get(0);
        assertEquals("Home & Kitchen", homeKitchen.category());
        assertEquals(375, homeKitchen.totalQuantity()); // 100 + 75 + 200
        assertEquals(3, homeKitchen.productCount());
        verify(productRepository).findAll();
    }
}


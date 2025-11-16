package com.example.cis4900.spring.template.controller;

import com.example.cis4900.spring.template.dto.CategoryTotalDto;
import com.example.cis4900.spring.template.dto.InventorySummaryResponse;
import com.example.cis4900.spring.template.dto.ProductInventoryDto;
import com.example.cis4900.spring.template.service.InventoryService;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.LoggerContext;
import org.slf4j.LoggerFactory;
import com.example.cis4900.spring.template.config.TestExceptionHandlerConfig;

@WebMvcTest(InventoryController.class)
@Import(TestExceptionHandlerConfig.class)
class InventoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private InventoryService inventoryService;

    @BeforeEach
    void setUp() {
        // Enable debug logging to ensure LOG.debug line is covered
        LoggerContext loggerContext = (LoggerContext) LoggerFactory.getILoggerFactory();
        Logger logger = loggerContext.getLogger("com.example.cis4900.spring.template.controller.InventoryController");
        logger.setLevel(Level.DEBUG);
    }

    @Test
    void getInventorySummary_WithNormalData_ReturnsOk() throws Exception {
        // Given
        List<ProductInventoryDto> products = List.of(
                new ProductInventoryDto(1L, "SKU001", "Product 1", "Home & Kitchen", 100),
                new ProductInventoryDto(2L, "SKU002", "Product 2", "Electronics", 50)
        );
        List<CategoryTotalDto> categoryTotals = List.of(
                new CategoryTotalDto("Home & Kitchen", 100, 1),
                new CategoryTotalDto("Electronics", 50, 1)
        );
        InventorySummaryResponse.InventorySummary summary = new InventorySummaryResponse.InventorySummary(2, 150, 2);
        InventorySummaryResponse response = new InventorySummaryResponse(products, categoryTotals, summary);

        when(inventoryService.getInventorySummary()).thenReturn(response);

        // When & Then
        mockMvc.perform(get("/api/inventory/summary"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.products").isArray())
                .andExpect(jsonPath("$.products.length()").value(2))
                .andExpect(jsonPath("$.categoryTotals").isArray())
                .andExpect(jsonPath("$.categoryTotals.length()").value(2))
                .andExpect(jsonPath("$.overallSummary.totalProducts").value(2))
                .andExpect(jsonPath("$.overallSummary.totalQuantity").value(150))
                .andExpect(jsonPath("$.overallSummary.categoriesCount").value(2));
    }

    @Test
    void getInventorySummary_WithZeroStockProducts_ReturnsZeroStockProducts() throws Exception {
        // Given
        List<ProductInventoryDto> products = List.of(
                new ProductInventoryDto(1L, "SKU001", "Product 1", "Home & Kitchen", 0),
                new ProductInventoryDto(2L, "SKU002", "Product 2", "Electronics", 0)
        );
        List<CategoryTotalDto> categoryTotals = List.of(
                new CategoryTotalDto("Home & Kitchen", 0, 1),
                new CategoryTotalDto("Electronics", 0, 1)
        );
        InventorySummaryResponse.InventorySummary summary = new InventorySummaryResponse.InventorySummary(2, 0, 2);
        InventorySummaryResponse response = new InventorySummaryResponse(products, categoryTotals, summary);

        when(inventoryService.getInventorySummary()).thenReturn(response);

        // When & Then
        mockMvc.perform(get("/api/inventory/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.products[0].quantity").value(0))
                .andExpect(jsonPath("$.products[1].quantity").value(0))
                .andExpect(jsonPath("$.overallSummary.totalQuantity").value(0));
    }

    @Test
    void getInventorySummary_WithEmptyInventory_ReturnsEmptyStructure() throws Exception {
        // Given
        InventorySummaryResponse response = new InventorySummaryResponse(
                List.of(),
                List.of(),
                new InventorySummaryResponse.InventorySummary(0, 0, 0)
        );

        when(inventoryService.getInventorySummary()).thenReturn(response);

        // When & Then
        mockMvc.perform(get("/api/inventory/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.products").isEmpty())
                .andExpect(jsonPath("$.categoryTotals").isEmpty())
                .andExpect(jsonPath("$.overallSummary.totalProducts").value(0))
                .andExpect(jsonPath("$.overallSummary.totalQuantity").value(0))
                .andExpect(jsonPath("$.overallSummary.categoriesCount").value(0));
    }

    @Test
    void getInventorySummary_WithMultipleCategories_ReturnsCategoryTotals() throws Exception {
        // Given
        List<ProductInventoryDto> products = List.of(
                new ProductInventoryDto(1L, "SKU001", "Product 1", "Home & Kitchen", 100),
                new ProductInventoryDto(2L, "SKU002", "Product 2", "Home & Kitchen", 75),
                new ProductInventoryDto(3L, "SKU003", "Product 3", "Electronics", 50),
                new ProductInventoryDto(4L, "SKU004", "Product 4", "Toys & Games", 25)
        );
        List<CategoryTotalDto> categoryTotals = List.of(
                new CategoryTotalDto("Electronics", 50, 1),
                new CategoryTotalDto("Home & Kitchen", 175, 2),
                new CategoryTotalDto("Toys & Games", 25, 1)
        );
        InventorySummaryResponse.InventorySummary summary = new InventorySummaryResponse.InventorySummary(4, 250, 3);
        InventorySummaryResponse response = new InventorySummaryResponse(products, categoryTotals, summary);

        when(inventoryService.getInventorySummary()).thenReturn(response);

        // When & Then
        mockMvc.perform(get("/api/inventory/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.categoryTotals.length()").value(3))
                .andExpect(jsonPath("$.categoryTotals[0].category").value("Electronics"))
                .andExpect(jsonPath("$.categoryTotals[0].totalQuantity").value(50))
                .andExpect(jsonPath("$.categoryTotals[0].productCount").value(1))
                .andExpect(jsonPath("$.categoryTotals[1].category").value("Home & Kitchen"))
                .andExpect(jsonPath("$.categoryTotals[1].totalQuantity").value(175))
                .andExpect(jsonPath("$.categoryTotals[1].productCount").value(2));
    }

    @Test
    void getInventorySummary_WithNullCategory_ReturnsUncategorized() throws Exception {
        // Given
        List<ProductInventoryDto> products = List.of(
                new ProductInventoryDto(1L, "SKU001", "Product 1", "Uncategorized", 100)
        );
        List<CategoryTotalDto> categoryTotals = List.of(
                new CategoryTotalDto("Uncategorized", 100, 1)
        );
        InventorySummaryResponse.InventorySummary summary = new InventorySummaryResponse.InventorySummary(1, 100, 1);
        InventorySummaryResponse response = new InventorySummaryResponse(products, categoryTotals, summary);

        when(inventoryService.getInventorySummary()).thenReturn(response);

        // When & Then
        mockMvc.perform(get("/api/inventory/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.products[0].category").value("Uncategorized"))
                .andExpect(jsonPath("$.categoryTotals[0].category").value("Uncategorized"));
    }

    @Test
    void getInventorySummary_ValidatesResponseSchema() throws Exception {
        // Given
        List<ProductInventoryDto> products = List.of(
                new ProductInventoryDto(1L, "SKU001", "Product 1", "Home & Kitchen", 100)
        );
        List<CategoryTotalDto> categoryTotals = List.of(
                new CategoryTotalDto("Home & Kitchen", 100, 1)
        );
        InventorySummaryResponse.InventorySummary summary = new InventorySummaryResponse.InventorySummary(1, 100, 1);
        InventorySummaryResponse response = new InventorySummaryResponse(products, categoryTotals, summary);

        when(inventoryService.getInventorySummary()).thenReturn(response);

        // When & Then - Validate response structure
        mockMvc.perform(get("/api/inventory/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.products").exists())
                .andExpect(jsonPath("$.categoryTotals").exists())
                .andExpect(jsonPath("$.overallSummary").exists())
                .andExpect(jsonPath("$.products[0].id").exists())
                .andExpect(jsonPath("$.products[0].sku").exists())
                .andExpect(jsonPath("$.products[0].name").exists())
                .andExpect(jsonPath("$.products[0].category").exists())
                .andExpect(jsonPath("$.products[0].quantity").exists())
                .andExpect(jsonPath("$.categoryTotals[0].category").exists())
                .andExpect(jsonPath("$.categoryTotals[0].totalQuantity").exists())
                .andExpect(jsonPath("$.categoryTotals[0].productCount").exists())
                .andExpect(jsonPath("$.overallSummary.totalProducts").exists())
                .andExpect(jsonPath("$.overallSummary.totalQuantity").exists())
                .andExpect(jsonPath("$.overallSummary.categoriesCount").exists());
    }

    @Test
    void getInventorySummary_WithLargeDataset_ReturnsAllProducts() throws Exception {
        // Given - Simulate large dataset
        List<ProductInventoryDto> products = new java.util.ArrayList<>();
        for (int i = 1; i <= 100; i++) {
            products.add(new ProductInventoryDto(
                    (long) i,
                    "SKU" + String.format("%03d", i),
                    "Product " + i,
                    "Category " + (i % 5),
                    i * 10
            ));
        }
        List<CategoryTotalDto> categoryTotals = List.of(
                new CategoryTotalDto("Category 0", 2000, 20),
                new CategoryTotalDto("Category 1", 2100, 20),
                new CategoryTotalDto("Category 2", 2200, 20),
                new CategoryTotalDto("Category 3", 2300, 20),
                new CategoryTotalDto("Category 4", 2400, 20)
        );
        InventorySummaryResponse.InventorySummary summary = new InventorySummaryResponse.InventorySummary(100, 11000, 5);
        InventorySummaryResponse response = new InventorySummaryResponse(products, categoryTotals, summary);

        when(inventoryService.getInventorySummary()).thenReturn(response);

        // When & Then
        mockMvc.perform(get("/api/inventory/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.products.length()").value(100))
                .andExpect(jsonPath("$.overallSummary.totalProducts").value(100))
                .andExpect(jsonPath("$.overallSummary.totalQuantity").value(11000));
    }
}


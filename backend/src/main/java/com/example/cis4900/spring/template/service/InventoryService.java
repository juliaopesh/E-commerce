package com.example.cis4900.spring.template.service;

import com.example.cis4900.spring.template.dto.CategoryTotalDto;
import com.example.cis4900.spring.template.dto.InventorySummaryResponse;
import com.example.cis4900.spring.template.dto.ProductInventoryDto;
import com.example.cis4900.spring.template.model.Product;
import com.example.cis4900.spring.template.repository.ProductRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

@Service
public class InventoryService {

    private static final Logger LOG = LoggerFactory.getLogger(InventoryService.class);
    private static final String UNCATEGORIZED = "Uncategorized";

    private final ProductRepository productRepository;

    public InventoryService(final ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public InventorySummaryResponse getInventorySummary() {
        LOG.debug("Retrieving inventory summary");

        List<Product> allProducts = productRepository.findAll();

        // Convert products to DTOs, handling null quantities as 0
        List<ProductInventoryDto> productInventories = allProducts.stream()
                .map(this::toProductInventoryDto)
                .collect(Collectors.toList());

        // Compute category totals
        List<CategoryTotalDto> categoryTotals = computeCategoryTotals(allProducts);

        // Compute overall summary
        InventorySummaryResponse.InventorySummary overallSummary = computeOverallSummary(
                allProducts,
                categoryTotals
        );

        LOG.debug("Inventory summary: {} products, {} categories, total quantity: {}",
                overallSummary.totalProducts(),
                overallSummary.categoriesCount(),
                overallSummary.totalQuantity());

        return new InventorySummaryResponse(
                productInventories,
                categoryTotals,
                overallSummary
        );
    }

    public ProductInventoryDto updateQuantity(final Long productId, final int quantity) {
        if (quantity < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Quantity cannot be negative.");
        }

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Product with id " + productId + " not found."
                ));

        product.setAvailableQuantity(quantity);
        Product saved = productRepository.save(product);

        LOG.debug("Updated quantity for product {} (sku={}): {}", productId, saved.getSku(), quantity);
        return toProductInventoryDto(saved);
    }

    private ProductInventoryDto toProductInventoryDto(final Product product) {
        Integer quantity = product.getAvailableQuantity() != null
                ? product.getAvailableQuantity()
                : 0;

        String category = StringUtils.hasText(product.getCategory())
                ? product.getCategory()
                : UNCATEGORIZED;

        return new ProductInventoryDto(
                product.getId(),
                product.getSku(),
                product.getName(),
                category,
                quantity
        );
    }

    private List<CategoryTotalDto> computeCategoryTotals(final List<Product> products) {
        // Group products by category (treating null/empty as "Uncategorized")
        Map<String, List<Product>> productsByCategory = products.stream()
                .collect(Collectors.groupingBy(product ->
                        StringUtils.hasText(product.getCategory())
                                ? product.getCategory()
                                : UNCATEGORIZED
                ));

        // Compute totals for each category
        List<CategoryTotalDto> categoryTotals = new ArrayList<>();
        for (Map.Entry<String, List<Product>> entry : productsByCategory.entrySet()) {
            String category = entry.getKey();
            List<Product> categoryProducts = entry.getValue();

            int totalQuantity = categoryProducts.stream()
                    .mapToInt(product -> product.getAvailableQuantity() != null
                            ? product.getAvailableQuantity()
                            : 0)
                    .sum();

            categoryTotals.add(new CategoryTotalDto(
                    category,
                    totalQuantity,
                    categoryProducts.size()
            ));
        }

        // Sort by category name for consistent ordering
        categoryTotals.sort((a, b) -> {
            // Put "Uncategorized" at the end
            if (UNCATEGORIZED.equals(a.category()) && !UNCATEGORIZED.equals(b.category())) {
                return 1;
            }
            if (!UNCATEGORIZED.equals(a.category()) && UNCATEGORIZED.equals(b.category())) {
                return -1;
            }
            return a.category().compareToIgnoreCase(b.category());
        });

        return categoryTotals;
    }

    private InventorySummaryResponse.InventorySummary computeOverallSummary(
            final List<Product> products,
            final List<CategoryTotalDto> categoryTotals
    ) {
        int totalProducts = products.size();
        int totalQuantity = products.stream()
                .mapToInt(product -> product.getAvailableQuantity() != null
                        ? product.getAvailableQuantity()
                        : 0)
                .sum();
        int categoriesCount = categoryTotals.size();

        return new InventorySummaryResponse.InventorySummary(
                totalProducts,
                totalQuantity,
                categoriesCount
        );
    }
}


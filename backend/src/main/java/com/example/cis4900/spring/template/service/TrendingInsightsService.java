package com.example.cis4900.spring.template.service;

import com.example.cis4900.spring.template.dto.TrendingCategoryDto;
import com.example.cis4900.spring.template.dto.TrendingInsightsResponse;
import com.example.cis4900.spring.template.dto.TrendingProductDto;
import com.example.cis4900.spring.template.model.Product;
import com.example.cis4900.spring.template.repository.ProductRepository;
import java.time.Duration;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class TrendingInsightsService {

    private static final Logger LOG = LoggerFactory.getLogger(TrendingInsightsService.class);

    private static final int TRENDING_SECTION_LIMIT = 7;
    private static final int TRACKED_PRODUCTS_LIMIT = 30;
    private static final int TRENDING_CATEGORY_LIMIT = 5;
    private static final Duration CACHE_TTL = Duration.ofMinutes(5);
    private static final String UNCATEGORIZED = "Uncategorized";

    private final ProductRepository productRepository;

    private volatile TrendingSnapshot cachedSnapshot;
    private volatile Instant lastComputed = Instant.EPOCH;

    public TrendingInsightsService(final ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public TrendingInsightsResponse getTrendingInsights() {
        TrendingSnapshot snapshot = getSnapshot();
        String refreshedAt = DateTimeFormatter.ISO_INSTANT.format(snapshot.generatedAt());
        return new TrendingInsightsResponse(
                snapshot.trendingProducts(),
                snapshot.trendingCategories(),
                refreshedAt,
                snapshot.popularityByProductId().size()
        );
    }

    public TrendingSnapshot getSnapshot() {
        TrendingSnapshot snapshot = cachedSnapshot;
        Instant now = Instant.now();
        if (snapshot == null || Duration.between(lastComputed, now).compareTo(CACHE_TTL) > 0) {
            synchronized (this) {
                snapshot = cachedSnapshot;
                if (snapshot == null || Duration.between(lastComputed, now).compareTo(CACHE_TTL) > 0) {
                    snapshot = computeSnapshot();
                    cachedSnapshot = snapshot;
                    lastComputed = snapshot.generatedAt();
                }
            }
        }
        return snapshot;
    }

    private TrendingSnapshot computeSnapshot() {
        List<Product> products = productRepository.findAll();
        if (products.isEmpty()) {
            LOG.debug("No products available when computing trending snapshot");
            return new TrendingSnapshot(Map.of(), List.of(), List.of(), Instant.now());
        }

        List<Product> rankedProducts = products.stream()
                .filter(product -> safeQuantity(product) > 0)
                .sorted((a, b) -> Integer.compare(safeQuantity(b), safeQuantity(a)))
                .collect(Collectors.toList());

        Map<Long, PopularityInfo> popularityById = new LinkedHashMap<>();
        List<TrendingProductDto> trendingProducts = new ArrayList<>();

        int maxQuantity = rankedProducts.isEmpty() ? 0 : safeQuantity(rankedProducts.get(0));
        int trackedLimit = Math.min(TRACKED_PRODUCTS_LIMIT, rankedProducts.size());

        for (int i = 0; i < trackedLimit; i++) {
            Product product = rankedProducts.get(i);
            int quantity = safeQuantity(product);
            int score = maxQuantity == 0 ? 0 : (int) Math.round((quantity / (double) maxQuantity) * 100);
            String reason = buildTrendReason(quantity);

            popularityById.put(product.getId(), new PopularityInfo(score, i + 1, reason));

            if (i < TRENDING_SECTION_LIMIT) {
                trendingProducts.add(toTrendingProductDto(product, score, reason));
            }
        }

        List<TrendingCategoryDto> trendingCategories = computeCategoryTrends(products);

        TrendingSnapshot snapshot = new TrendingSnapshot(
                Map.copyOf(popularityById),
                List.copyOf(trendingProducts),
                List.copyOf(trendingCategories),
                Instant.now()
        );

        LOG.debug("Computed trending snapshot with {} trending products and {} categories",
                trendingProducts.size(),
                trendingCategories.size());
        return snapshot;
    }

    private List<TrendingCategoryDto> computeCategoryTrends(final List<Product> products) {
        Map<String, CategoryRollup> rollups = new HashMap<>();
        int totalPurchases = 0;

        for (Product product : products) {
            String category = resolveCategory(product.getCategory());
            int quantity = safeQuantity(product);
            totalPurchases += quantity;

            CategoryRollup rollup = rollups.computeIfAbsent(category, key -> new CategoryRollup());
            rollup.addProduct(quantity);
        }

        int grandTotal = totalPurchases;
        return rollups.entrySet().stream()
                .sorted((a, b) -> Integer.compare(b.getValue().getTotalPurchases(), a.getValue().getTotalPurchases()))
                .limit(TRENDING_CATEGORY_LIMIT)
                .map(entry -> {
                    CategoryRollup rollup = entry.getValue();
                    double share = roundOneDecimal(rollup.calculateMarketShare(grandTotal));
                    return new TrendingCategoryDto(
                            entry.getKey(),
                            rollup.getTotalPurchases(),
                            rollup.getProductCount(),
                            share
                    );
                })
                .collect(Collectors.toList());
    }

    private TrendingProductDto toTrendingProductDto(
            final Product product,
            final int score,
            final String reason
    ) {
        return new TrendingProductDto(
                product.getId(),
                product.getSku(),
                product.getName(),
                resolveCategory(product.getCategory()),
                product.getPrice(),
                product.getAvailableQuantity(),
                score,
                reason
        );
    }

    private int safeQuantity(final Product product) {
        return Objects.requireNonNullElse(product.getAvailableQuantity(), 0);
    }

    private String resolveCategory(final String category) {
        return StringUtils.hasText(category) ? category : UNCATEGORIZED;
    }

    private double roundOneDecimal(final double value) {
        return Math.round(value * 10.0) / 10.0;
    }

    private String buildTrendReason(final int quantity) {
        if (quantity >= 500) {
            return "Neighborhood favorite";
        }
        if (quantity >= 200) {
            return "Selling quickly";
        }
        if (quantity >= 50) {
            return "Gaining momentum";
        }
        return "New interest";
    }

    private static final class CategoryRollup {
        private int totalPurchases;
        private int productCount;

        CategoryRollup() {
            this.totalPurchases = 0;
            this.productCount = 0;
        }

        void addProduct(final int quantity) {
            if (quantity < 0) {
                throw new IllegalArgumentException("Quantity cannot be negative");
            }
            this.totalPurchases += quantity;
            this.productCount += 1;
        }

        int getTotalPurchases() {
            return totalPurchases;
        }

        int getProductCount() {
            return productCount;
        }

        double calculateMarketShare(final int grandTotal) {
            if (grandTotal <= 0) {
                return 0.0;
            }
            return (totalPurchases * 100.0) / grandTotal;
        }
    }
}

package com.example.cis4900.spring.template.service;

import com.example.cis4900.spring.template.model.Product;
import com.example.cis4900.spring.template.repository.ProductRepository;
import java.io.IOException;
import java.io.Reader;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
@ConditionalOnProperty(name = "app.product-data.seed-enabled", havingValue = "true", matchIfMissing = true)
public class ProductDataLoader implements CommandLineRunner {

    private static final Logger LOG = LoggerFactory.getLogger(ProductDataLoader.class);
    private static final String DEFAULT_IMAGE_URL = "https://via.placeholder.com/300?text=Local+Product";

    private final ProductRepository productRepository;
    private final String csvPath;
    private final int batchSize;
    private final int maxProducts;

    public ProductDataLoader(
            final ProductRepository productRepository,
            @Value("${app.product-data.csv-path:data/online_retail_II.csv}") final String csvPath,
            @Value("${app.product-data.batch-size:500}") final int batchSize,
            @Value("${app.product-data.max-products:4000}") final int maxProducts
    ) {
        this.productRepository = productRepository;
        this.csvPath = csvPath;
        this.batchSize = Math.max(batchSize, 50);
        this.maxProducts = maxProducts;
    }

    @Override
    public void run(final String... args) {
        if (productRepository.count() > 0) {
            LOG.info("Skipping product data load: products already present in database.");
            return;
        }

        Path path = resolveCsvPath(csvPath);
        if (path == null) {
            if (LOG.isWarnEnabled()) {
                LOG.warn("Product data CSV not found. Skipping seed process. Looked for path '{}'", csvPath);
            }
            return;
        }

        if (LOG.isInfoEnabled()) {
            LOG.info("Loading product catalog from CSV: {}", path.toAbsolutePath());
        }
        Map<String, AggregatedProduct> aggregatedProducts = parseCsv(path);

        if (aggregatedProducts.isEmpty()) {
            if (LOG.isWarnEnabled()) {
                LOG.warn("No products were parsed from CSV. Seed process finished without inserts.");
            }
            return;
        }

        persistProducts(aggregatedProducts);
        if (LOG.isInfoEnabled()) {
            LOG.info("Seeded {} products into the catalog.", productRepository.count());
        }
    }

    private Path resolveCsvPath(final String configuredPath) {
        try {
            Path path = Paths.get(configuredPath);
            if (!Files.exists(path)) {
                return null;
            }
            return path;
        } catch (Exception ex) {
            if (LOG.isWarnEnabled()) {
                LOG.warn("Unable to resolve CSV path '{}': {}", configuredPath, ex.getMessage());
            }
            return null;
        }
    }

    private Map<String, AggregatedProduct> parseCsv(final Path path) {
        Map<String, AggregatedProduct> aggregate = new HashMap<>();

        try (Reader reader = Files.newBufferedReader(path);
             CSVParser parser = createCsvFormat().parse(reader)) {

            for (CSVRecord record : parser) {
                Optional<AggregatedProduct> aggregatedProduct = toAggregatedProduct(record, aggregate);
                if (aggregatedProduct.isEmpty()) {
                    continue;
                }

                AggregatedProduct updated = aggregatedProduct.get();
                aggregate.put(updated.getSku(), updated);

                if (shouldStopImport(aggregate.size())) {
                    if (LOG.isInfoEnabled()) {
                        LOG.info("Reached configured product cap ({}). Stopping CSV import early.", maxProducts);
                    }
                    break;
                }
            }
        } catch (IOException ex) {
            if (LOG.isErrorEnabled()) {
                LOG.error("Failed to read CSV file: {}", ex.getMessage(), ex);
            }
        }

        return aggregate;
    }

    private CSVFormat createCsvFormat() {
        return CSVFormat.DEFAULT.builder()
                .setHeader()
                .setSkipHeaderRecord(true)
                .setIgnoreEmptyLines(true)
                .setTrim(true)
                .build();
    }

    private boolean shouldStopImport(final int currentSize) {
        return maxProducts > 0 && currentSize >= maxProducts;
    }

    private Optional<AggregatedProduct> toAggregatedProduct(
            final CSVRecord record,
            final Map<String, AggregatedProduct> aggregate
    ) {
        String sku = normalizeSku(record.get("StockCode"));
        if (!StringUtils.hasText(sku)) {
            return Optional.empty();
        }

        String rawDescription = record.get("Description");
        String description = normalizeDescription(rawDescription);
        if (!StringUtils.hasText(description)) {
            description = "Local Marketplace Product";
        }

        BigDecimal price = parsePrice(record.get("Price"));
        int quantity = parseQuantity(record.get("Quantity"));
    
        String country = normalizeCountry(record.get("Country"));

        AggregatedProduct existing = aggregate.get(sku);
        if (existing == null) {
            String category = ProductCategoryClassifier.classify(description);
            AggregatedProduct created = new AggregatedProduct(
                    sku,
                    description,
                    category,
                    price,
                    Math.max(quantity, 0),
                    description,
                    DEFAULT_IMAGE_URL,
                    country
            );
            return Optional.of(created);
        }

        existing.merge(price, quantity, description, country);
        return Optional.of(existing);
    }

    private String normalizeSku(final String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        return value.strip().toUpperCase(Locale.US);
    }

    private String normalizeDescription(final String value) {
        if (value == null) {
            return null;
        }

        return value.strip().replaceAll("\\s+", " ");
    }

    private String normalizeCountry(final String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        return value.strip();
    }

    private BigDecimal parsePrice(final String priceValue) {
        if (!StringUtils.hasText(priceValue)) {
            return BigDecimal.ZERO;
        }
        try {
            BigDecimal parsed = new BigDecimal(priceValue.trim());
            if (parsed.compareTo(BigDecimal.ZERO) < 0) {
                return BigDecimal.ZERO;
            }
            return parsed.setScale(2, RoundingMode.HALF_UP);
        } catch (NumberFormatException ex) {
            return BigDecimal.ZERO;
        }
    }

    private int parseQuantity(final String quantityValue) {
        if (!StringUtils.hasText(quantityValue)) {
            return 0;
        }
        try {
            return Integer.parseInt(quantityValue.trim());
        } catch (NumberFormatException ex) {
            return 0;
        }
    }

    private void persistProducts(final Map<String, AggregatedProduct> aggregatedProducts) {
        List<Product> batch = new ArrayList<>(batchSize);
        for (AggregatedProduct aggregated : aggregatedProducts.values()) {
            Product product = aggregated.toProduct();
            batch.add(product);

            if (batch.size() >= batchSize) {
                productRepository.saveAll(batch);
                batch.clear();
            }
        }

        if (!batch.isEmpty()) {
            productRepository.saveAll(batch);
        }
    }

    private static final class AggregatedProduct {
        private final String sku;
        private String name;
        private String category;
        private BigDecimal price;
        private int availableQuantity;
        private String description;
        private String imageUrl;
        private String country;

        AggregatedProduct(
                final String sku,
                final String name,
                final String category,
                final BigDecimal price,
                final int availableQuantity,
                final String description,
                final String imageUrl,
                final String country
        ) {
            this.sku = sku;
            this.name = name;
            this.category = category;
            this.price = price;
            this.availableQuantity = availableQuantity;
            this.description = description;
            this.imageUrl = imageUrl;
            this.country = country;
        }

        String getSku() {
            return sku;
        }

        void merge(final BigDecimal newPrice, final int quantityDelta, final String newDescription, final String newCountry) {
            if (StringUtils.hasText(newDescription) && newDescription.length() < this.name.length()) {
                this.name = newDescription;
                this.description = newDescription;
                this.category = ProductCategoryClassifier.classify(newDescription);
            } else if (!StringUtils.hasText(this.category)) {
                this.category = ProductCategoryClassifier.classify(this.name);
            }

            if (newPrice != null && newPrice.compareTo(BigDecimal.ZERO) > 0) {
                this.price = newPrice;
            }

            if (quantityDelta > 0) {
                this.availableQuantity += quantityDelta;
            }
            
            if (StringUtils.hasText(newCountry) && !StringUtils.hasText(this.country)) {
                this.country = newCountry;
            }
        }

        Product toProduct() {
            return new Product(
                    sku,
                    name,
                    category,
                    price != null ? price : BigDecimal.ZERO,
                    availableQuantity,
                    description,
                    imageUrl,
                    country
            );
        }
    }
}

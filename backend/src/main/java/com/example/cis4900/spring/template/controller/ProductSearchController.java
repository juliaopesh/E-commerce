package com.example.cis4900.spring.template.controller;

import com.example.cis4900.spring.template.dto.ProductSearchCriteria;
import com.example.cis4900.spring.template.dto.ProductSearchResponse;
import com.example.cis4900.spring.template.service.ProductSearchService;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "*")
@Validated
public class ProductSearchController {

    private static final Logger LOG = LoggerFactory.getLogger(ProductSearchController.class);

    private final ProductSearchService productSearchService;

    public ProductSearchController(
            final ProductSearchService productSearchService
    ) {
        this.productSearchService = productSearchService;
    }

    @GetMapping("/search")
    @ResponseStatus(HttpStatus.OK)
    public ProductSearchResponse searchProducts(
            @RequestParam(value = "keyword", required = false) final String keyword,
            @RequestParam(value = "category", required = false) final String category,
            @RequestParam(value = "country", required = false) final String country,
            @RequestParam(value = "minPrice", required = false) final BigDecimal minPrice,
            @RequestParam(value = "maxPrice", required = false) final BigDecimal maxPrice,
            @RequestParam(value = "inStock", required = false) final Boolean inStock,
            @RequestParam(value = "page", defaultValue = "0") @Min(0) final int page,
            @RequestParam(value = "size", defaultValue = "20") @Positive final int size,
            @RequestParam(value = "sort", required = false) final String sort
    ) {
        validatePriceRange(minPrice, maxPrice);

        ProductSearchCriteria criteria = new ProductSearchCriteria(
                keyword,
                category,
                country,
                minPrice,
                maxPrice,
                inStock,
                page,
                size,
                sort
        );

        LOG.debug("Processing product search request: {}", criteria);
        return productSearchService.search(criteria);
    }

    @GetMapping("/stats/distribution")
    @ResponseStatus(HttpStatus.OK)
    public java.util.List<com.example.cis4900.spring.template.dto.PriceDistributionDto> getPriceDistribution(
            @RequestParam(value = "category") final String category
    ) {
        if (!org.springframework.util.StringUtils.hasText(category)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Category is required");
        }
        return productSearchService.getPriceDistribution(category);
    }

    private void validatePriceRange(final BigDecimal minPrice, final BigDecimal maxPrice) {
        if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Minimum price cannot be greater than maximum price."
            );
        }
    }
}

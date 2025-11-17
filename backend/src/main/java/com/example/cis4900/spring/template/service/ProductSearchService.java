package com.example.cis4900.spring.template.service;

import com.example.cis4900.spring.template.dto.ProductDto;
import com.example.cis4900.spring.template.dto.ProductSearchCriteria;
import com.example.cis4900.spring.template.dto.ProductSearchResponse;
import com.example.cis4900.spring.template.model.Product;
import com.example.cis4900.spring.template.repository.ProductRepository;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class ProductSearchService {

    private static final Logger LOG = LoggerFactory.getLogger(ProductSearchService.class);
    private static final Sort DEFAULT_SORT = Sort.by("name").ascending();
    private static final Sort.Direction DEFAULT_DIRECTION = Sort.Direction.ASC;
    private static final int SORT_PROPERTY_INDEX = 0;
    private static final int SORT_DIRECTION_INDEX = 1;

    private final ProductRepository productRepository;
    private final TrendingInsightsService trendingInsightsService;

    public ProductSearchService(
            final ProductRepository productRepository,
            final TrendingInsightsService trendingInsightsService
    ) {
        this.productRepository = productRepository;
        this.trendingInsightsService = trendingInsightsService;
    }

    public ProductSearchResponse search(final ProductSearchCriteria criteria) {
        Specification<Product> specification = buildSpecification(criteria);
        Pageable pageable = buildPageable(criteria);

        Page<Product> page = productRepository.findAll(specification, pageable);
        TrendingSnapshot snapshot = trendingInsightsService.getSnapshot();
        List<ProductDto> products = page.stream()
                .map(product -> toDto(product, snapshot))
                .collect(Collectors.toList());

        if (LOG.isDebugEnabled()) {
            LOG.debug("Search returned {} results for criteria {}", page.getTotalElements(), criteria);
        }
        return new ProductSearchResponse(products, page.getTotalElements(), page.getNumber(), page.getSize());
    }

    private Specification<Product> buildSpecification(final ProductSearchCriteria criteria) {
        return (root, query, builder) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (StringUtils.hasText(criteria.keyword())) {
                String likeTerm = "%" + criteria.keyword().toLowerCase(Locale.US) + "%";
                predicates.add(
                        builder.or(
                                builder.like(builder.lower(root.get("name")), likeTerm),
                                builder.like(builder.lower(root.get("description")), likeTerm),
                                builder.like(builder.lower(root.get("sku")), likeTerm)
                        )
                );
            }

            if (StringUtils.hasText(criteria.category())) {
                String categoryTerm = criteria.category().toLowerCase(Locale.US);
                predicates.add(builder.equal(builder.lower(root.get("category")), categoryTerm));
            }

            if (StringUtils.hasText(criteria.country())) {
                String countryTerm = criteria.country().toLowerCase(Locale.US);
                predicates.add(builder.equal(builder.lower(root.get("country")), countryTerm));
            }

            if (criteria.minPrice() != null) {
                predicates.add(builder.greaterThanOrEqualTo(root.get("price"), criteria.minPrice()));
            }

            if (criteria.maxPrice() != null) {
                predicates.add(builder.lessThanOrEqualTo(root.get("price"), criteria.maxPrice()));
            }

            if (Boolean.TRUE.equals(criteria.inStock())) {
                predicates.add(builder.greaterThan(root.get("availableQuantity"), 0));
            }

            return builder.and(predicates.toArray(new Predicate[0]));
        };
    }

    private Pageable buildPageable(final ProductSearchCriteria criteria) {
        Sort sort = parseSort(criteria.sort());
        return PageRequest.of(criteria.page(), criteria.size(), sort);
    }

    private Sort parseSort(final String rawSort) {
        if (!StringUtils.hasText(rawSort)) {
            return DEFAULT_SORT;
        }

        String[] parts = rawSort.split(",");
        final String property = parts[SORT_PROPERTY_INDEX].trim();
        if (!StringUtils.hasText(property)) {
            return DEFAULT_SORT;
        }

        if (!isSortableProperty(property)) {
            return DEFAULT_SORT;
        }

        final Sort.Direction direction = extractDirection(parts);
        return Sort.by(direction, property);
    }

    private Sort.Direction extractDirection(final String... parts) {
        if (parts.length <= SORT_DIRECTION_INDEX) {
            return DEFAULT_DIRECTION;
        }
        final String rawDirection = parts[SORT_DIRECTION_INDEX];
        return parseDirection(rawDirection);
    }

    private Sort.Direction parseDirection(final String rawDirection) {
        if (!StringUtils.hasText(rawDirection)) {
            return DEFAULT_DIRECTION;
        }
        try {
            return Sort.Direction.valueOf(rawDirection.trim().toUpperCase(Locale.US));
        } catch (IllegalArgumentException ex) {
            return DEFAULT_DIRECTION;
        }
    }

    private boolean isSortableProperty(final String property) {
        return "name".equalsIgnoreCase(property)
                || "price".equalsIgnoreCase(property)
                || "availableQuantity".equalsIgnoreCase(property)
                || "category".equalsIgnoreCase(property)
                || "country".equalsIgnoreCase(property);
    }

    private ProductDto toDto(final Product product, final TrendingSnapshot snapshot) {
        PopularityInfo popularityInfo = snapshot.popularityByProductId().get(product.getId());
        boolean trending = popularityInfo != null;
        int popularityScore = popularityInfo != null ? popularityInfo.score() : 0;
        String trendReason = popularityInfo != null ? popularityInfo.reason() : null;

        return new ProductDto(
                product.getId(),
                product.getSku(),
                product.getName(),
                product.getCategory(),
                product.getPrice(),
                product.getAvailableQuantity(),
                product.getDescription(),
                product.getImageUrl(),
                trending,
                popularityScore,
                trendReason,
                product.getCountry()

        );
    }
}

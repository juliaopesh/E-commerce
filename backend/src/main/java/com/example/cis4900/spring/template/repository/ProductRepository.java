package com.example.cis4900.spring.template.repository;

import com.example.cis4900.spring.template.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {

    boolean existsBySku(String sku);

    @org.springframework.data.jpa.repository.Query("SELECT p.price FROM Product p WHERE LOWER(p.category) = LOWER(:category)")
    java.util.List<java.math.BigDecimal> findPricesByCategory(@org.springframework.data.repository.query.Param("category") String category);
}


package com.shruti.orderplatform.repository;

import com.shruti.orderplatform.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findBySku(String sku);

    List<Product> findByCategory(String category);

    // Custom query for stock check
    List<Product> findByStockGreaterThan(int stock);
}
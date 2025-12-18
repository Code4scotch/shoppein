package com.alox.shoppein.repository;

import com.alox.shoppein.domain.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    // Stock management
    Optional<Product> findByIdAndStockGreaterThanEqual(Long id, Integer quantity);

    // Search & filtering
    List<Product> findByNameContainingIgnoreCase(String name);

    @Query("SELECT p FROM Product p WHERE p.price BETWEEN :min AND :max")
    List<Product> findByPriceBetween(@Param("min") BigDecimal min, @Param("max") BigDecimal max);

    // Business queries
    @Query("SELECT SUM(p.stock) FROM Product p")
    Long getTotalInventory();

    List<Product> findByStockLessThanEqualOrderByStockAsc(Integer lowStockThreshold);
}

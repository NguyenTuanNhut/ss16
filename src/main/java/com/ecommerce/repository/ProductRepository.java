package com.ecommerce.repository;

import com.ecommerce.dto.ProductSalesStats;
import com.ecommerce.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {
    Page<Product> findByNameContainingIgnoreCase(String name, Pageable pageable);

    Page<Product> findByCategoryId(Long categoryId, Pageable pageable);

    Page<Product> findByPriceBetween(BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable);

    @Query("SELECT p FROM Product p WHERE p.name LIKE %:keyword% " +
            "AND p.category.id = :categoryId " +
            "AND p.price BETWEEN :minPrice AND :maxPrice " +
            "ORDER BY p.id DESC")
    Page<Product> searchProducts(
            @Param("keyword") String keyword,
            @Param("categoryId") Long categoryId,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice,
            Pageable pageable
    );

    @Query(value = "SELECT p.id as productId, p.name as productName, " +
            "SUM(od.quantity) as totalQuantitySold, " +
            "SUM(od.subtotal) as totalRevenue " +
            "FROM products p " +
            "JOIN order_details od ON p.id = od.product_id " +
            "GROUP BY p.id, p.name " +
            "ORDER BY SUM(od.quantity) DESC " +
            "LIMIT 5", nativeQuery = true)
    List<ProductSalesStats> getTopSellingProducts();
}
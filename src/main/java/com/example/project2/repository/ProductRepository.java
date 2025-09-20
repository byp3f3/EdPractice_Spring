package com.example.project2.repository;

import com.example.project2.entity.Product;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Set;

@Repository
public interface ProductRepository extends BaseRepository<Product, Long> {
    @Query("SELECT p FROM Product p WHERE p.category.id = :categoryId AND (p.stockQuantity IS NULL OR p.stockQuantity > 0)")
    List<Product> findByCategoryId(@Param("categoryId") Long categoryId);
    
    List<Product> findByNameContainingIgnoreCase(String name);
    
    @Query("SELECT DISTINCT p FROM Product p LEFT JOIN FETCH p.images WHERE (p.stockQuantity IS NULL OR p.stockQuantity > 0)")
    List<Product> findAllWithImages();
    
    @Query("SELECT DISTINCT p FROM Product p LEFT JOIN FETCH p.attributes WHERE (p.stockQuantity IS NULL OR p.stockQuantity > 0)")
    List<Product> findAllWithAttributes();
    
    @Query("SELECT p FROM Product p WHERE (p.stockQuantity IS NULL OR p.stockQuantity > 0)")
    List<Product> findAllWithStock();
    
    List<Product> findByStockQuantityGreaterThan(Integer stockQuantity);
    
    List<Product> findByStockQuantityEquals(Integer stockQuantity);
}
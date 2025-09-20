package com.example.project2.repository;

import com.example.project2.entity.ProductAttribute;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ProductAttributeRepository extends BaseRepository<ProductAttribute, Long> {
    List<ProductAttribute> findByProductId(Long productId);
}
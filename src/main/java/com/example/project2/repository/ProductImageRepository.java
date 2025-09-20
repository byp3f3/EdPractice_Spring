package com.example.project2.repository;

import com.example.project2.entity.ProductImage;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductImageRepository extends BaseRepository<ProductImage, Long> {
}
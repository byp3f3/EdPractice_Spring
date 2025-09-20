package com.example.project2.service;

import com.example.project2.entity.Product;
import java.util.List;

public interface ProductService extends BaseService<Product, Long> {
    List<Product> findByCategoryId(Long categoryId);
    List<Product> searchByName(String name);
    List<Product> findAllWithImagesAndAttributes();
    long count();
    List<Product> findAllWithStock();
}
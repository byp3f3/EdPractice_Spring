package com.example.project2.service.impl;

import com.example.project2.entity.Product;
import com.example.project2.repository.ProductRepository;
import com.example.project2.service.ProductService;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ProductServiceImpl extends BaseServiceImpl<Product, Long, ProductRepository> implements ProductService {

    private final ProductRepository repository;

    public ProductServiceImpl(ProductRepository repository) {
        super(repository);
        this.repository = repository;
    }

    @Override
    public List<Product> findByCategoryId(Long categoryId) {
        return repository.findByCategoryId(categoryId).stream()
                .filter(product -> product.getStockQuantity() == null || product.getStockQuantity() > 0)
                .collect(Collectors.toList());
    }

    @Override
    public List<Product> searchByName(String name) {
        return repository.findByNameContainingIgnoreCase(name).stream()
                .filter(product -> product.getStockQuantity() == null || product.getStockQuantity() > 0)
                .collect(Collectors.toList());
    }

    @Override
    public List<Product> findAllWithImagesAndAttributes() {
        // Fetch products with images and attributes separately to avoid MultipleBagFetchException
        List<Product> productsWithImages = repository.findAllWithImages();
        List<Product> productsWithAttributes = repository.findAllWithAttributes();
        
        // Merge the collections
        Map<Long, Product> productMap = new HashMap<>();
        
        // Add all products with images to the map
        for (Product product : productsWithImages) {
            // Filter out products with zero stock
            if (product.getStockQuantity() == null || product.getStockQuantity() > 0) {
                productMap.put(product.getId(), product);
            }
        }
        
        // Add attributes to products
        for (Product product : productsWithAttributes) {
            // Filter out products with zero stock
            if (product.getStockQuantity() == null || product.getStockQuantity() > 0) {
                Product existingProduct = productMap.get(product.getId());
                if (existingProduct != null) {
                    existingProduct.setAttributes(product.getAttributes());
                } else {
                    productMap.put(product.getId(), product);
                }
            }
        }
        
        return new ArrayList<>(productMap.values());
    }

    @Override
    public long count() {
        // Count only products with stock > 0 or null stock
        return repository.findAll().stream()
                .filter(product -> product.getStockQuantity() == null || product.getStockQuantity() > 0)
                .count();
    }
    
    @Override
    public List<Product> findAllWithStock() {
        return repository.findAll().stream()
                .filter(product -> product.getStockQuantity() == null || product.getStockQuantity() > 0)
                .collect(Collectors.toList());
    }
}
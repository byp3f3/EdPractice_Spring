package com.example.project2.service;

import com.example.project2.entity.Category;
import java.util.Optional;

public interface CategoryService extends BaseService<Category, Long> {
    Optional<Category> findByName(String name);
}
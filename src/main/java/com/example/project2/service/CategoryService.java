package com.example.project2.service;

import com.example.project2.model.CategoryModel;

import java.util.List;
import java.util.Optional;

public interface CategoryService {
    List<CategoryModel> findAllCategories();
    Optional<CategoryModel> findCategoryById(Long id);
    CategoryModel createCategory(CategoryModel category);
    CategoryModel updateCategory(CategoryModel category);
    void deleteCategory(Long id);
}
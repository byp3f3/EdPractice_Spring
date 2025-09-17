package com.example.project2.controller;

import com.example.project2.model.CategoryModel;
import com.example.project2.service.CategoryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CategoryApiControllerTest {

    @Mock
    private CategoryService categoryService;

    @InjectMocks
    private CategoryApiController categoryApiController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void getAllCategories() {
        // Given
        CategoryModel category1 = new CategoryModel();
        category1.setId(1L);
        category1.setName("Category 1");
        category1.setOperationType(CategoryModel.OperationType.INCOME);

        CategoryModel category2 = new CategoryModel();
        category2.setId(2L);
        category2.setName("Category 2");
        category2.setOperationType(CategoryModel.OperationType.EXPENSE);

        List<CategoryModel> categories = Arrays.asList(category1, category2);
        when(categoryService.findAllCategories()).thenReturn(categories);

        // When
        List<CategoryModel> result = categoryApiController.getAllCategories();

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Category 1", result.get(0).getName());
        assertEquals("Category 2", result.get(1).getName());
        verify(categoryService, times(1)).findAllCategories();
    }

    @Test
    void getCategoryById() {
        // Given
        CategoryModel category = new CategoryModel();
        category.setId(1L);
        category.setName("Test Category");
        category.setOperationType(CategoryModel.OperationType.INCOME);
        
        when(categoryService.findCategoryById(1L)).thenReturn(Optional.of(category));

        // When
        CategoryModel result = categoryApiController.getCategoryById(1L);

        // Then
        assertNotNull(result);
        assertEquals("Test Category", result.getName());
        assertEquals(CategoryModel.OperationType.INCOME, result.getOperationType());
        verify(categoryService, times(1)).findCategoryById(1L);
    }

    @Test
    void getCategoryById_NotFound() {
        // Given
        when(categoryService.findCategoryById(1L)).thenReturn(Optional.empty());

        // When
        CategoryModel result = categoryApiController.getCategoryById(1L);

        // Then
        assertNull(result);
        verify(categoryService, times(1)).findCategoryById(1L);
    }

    @Test
    void createCategory() {
        // Given
        CategoryModel inputCategory = new CategoryModel();
        inputCategory.setName("New Category");
        inputCategory.setOperationType(CategoryModel.OperationType.INCOME);

        CategoryModel savedCategory = new CategoryModel();
        savedCategory.setId(1L);
        savedCategory.setName("New Category");
        savedCategory.setOperationType(CategoryModel.OperationType.INCOME);

        when(categoryService.createCategory(inputCategory)).thenReturn(savedCategory);

        // When
        CategoryModel result = categoryApiController.createCategory(inputCategory);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("New Category", result.getName());
        verify(categoryService, times(1)).createCategory(inputCategory);
    }

    @Test
    void updateCategory() {
        // Given
        CategoryModel inputCategory = new CategoryModel();
        inputCategory.setName("Updated Category");
        inputCategory.setOperationType(CategoryModel.OperationType.EXPENSE);

        CategoryModel updatedCategory = new CategoryModel();
        updatedCategory.setId(1L);
        updatedCategory.setName("Updated Category");
        updatedCategory.setOperationType(CategoryModel.OperationType.EXPENSE);

        when(categoryService.updateCategory(inputCategory)).thenReturn(updatedCategory);

        // When
        CategoryModel result = categoryApiController.updateCategory(1L, inputCategory);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Updated Category", result.getName());
        verify(categoryService, times(1)).updateCategory(inputCategory);
    }

    @Test
    void deleteCategory() {
        // When
        categoryApiController.deleteCategory(1L);

        // Then
        verify(categoryService, times(1)).deleteCategory(1L);
    }
}
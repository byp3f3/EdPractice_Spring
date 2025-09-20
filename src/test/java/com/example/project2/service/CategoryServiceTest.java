package com.example.project2.service;

import com.example.project2.entity.Category;
import com.example.project2.repository.CategoryRepository;
import com.example.project2.service.impl.CategoryServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class CategoryServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private CategoryServiceImpl categoryService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void findAll_ShouldReturnAllCategories() {
        // Given
        Category category1 = new Category("Комнатные", "Комнатные растения");
        Category category2 = new Category("Садовые", "Садовые растения");
        List<Category> categories = Arrays.asList(category1, category2);

        when(categoryRepository.findAll()).thenReturn(categories);

        // When
        List<Category> result = categoryService.findAll();

        // Then
        assertEquals(2, result.size());
        assertEquals("Комнатные", result.get(0).getName());
        assertEquals("Садовые", result.get(1).getName());
        verify(categoryRepository, times(1)).findAll();
    }

    @Test
    void save_ShouldSaveCategory() {
        // Given
        Category category = new Category("Кактусы", "Кактусы и суккуленты");
        when(categoryRepository.save(any(Category.class))).thenReturn(category);

        // When
        Category result = categoryService.save(category);

        // Then
        assertNotNull(result);
        assertEquals("Кактусы", result.getName());
        verify(categoryRepository, times(1)).save(category);
    }

    @Test
    void findById_WhenCategoryExists_ShouldReturnCategory() {
        // Given
        Long categoryId = 1L;
        Category category = new Category("Букеты", "Цветочные букеты");
        when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(category));

        // When
        Optional<Category> result = categoryService.findById(categoryId);

        // Then
        assertTrue(result.isPresent());
        assertEquals("Букеты", result.get().getName());
        verify(categoryRepository, times(1)).findById(categoryId);
    }

    @Test
    void findById_WhenCategoryNotExists_ShouldReturnEmpty() {
        // Given
        Long categoryId = 1L;
        when(categoryRepository.findById(categoryId)).thenReturn(Optional.empty());

        // When
        Optional<Category> result = categoryService.findById(categoryId);

        // Then
        assertFalse(result.isPresent());
        verify(categoryRepository, times(1)).findById(categoryId);
    }
}
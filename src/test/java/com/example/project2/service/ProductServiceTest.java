package com.example.project2.service;

import com.example.project2.entity.Category;
import com.example.project2.entity.Product;
import com.example.project2.repository.ProductRepository;
import com.example.project2.service.impl.ProductServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductServiceImpl productService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void findAll_ShouldReturnAllProducts() {
        // Given
        Category category = new Category("Комнатные", "Комнатные растения");
        Product product1 = new Product("Фикус", "Листопадное растение", new BigDecimal("1500.00"), 10, category);
        Product product2 = new Product("Монстера", "Тропическое растение", new BigDecimal("2500.00"), 5, category);
        List<Product> products = Arrays.asList(product1, product2);

        when(productRepository.findAll()).thenReturn(products);

        // When
        List<Product> result = productService.findAll();

        // Then
        assertEquals(2, result.size());
        assertEquals("Фикус", result.get(0).getName());
        assertEquals("Монстера", result.get(1).getName());
        verify(productRepository, times(1)).findAll();
    }

    @Test
    void save_ShouldSaveProduct() {
        // Given
        Category category = new Category("Комнатные", "Комнатные растения");
        Product product = new Product("Орхидея", "Цветущее растение", new BigDecimal("3500.00"), 3, category);
        when(productRepository.save(any(Product.class))).thenReturn(product);

        // When
        Product result = productService.save(product);

        // Then
        assertNotNull(result);
        assertEquals("Орхидея", result.getName());
        assertEquals(new BigDecimal("3500.00"), result.getPrice());
        verify(productRepository, times(1)).save(product);
    }

    @Test
    void findById_WhenProductExists_ShouldReturnProduct() {
        // Given
        Long productId = 1L;
        Category category = new Category("Комнатные", "Комнатные растения");
        Product product = new Product("Папоротник", "Растение с перистыми листьями", new BigDecimal("1200.00"), 8, category);
        when(productRepository.findById(productId)).thenReturn(Optional.of(product));

        // When
        Optional<Product> result = productService.findById(productId);

        // Then
        assertTrue(result.isPresent());
        assertEquals("Папоротник", result.get().getName());
        assertEquals(new BigDecimal("1200.00"), result.get().getPrice());
        verify(productRepository, times(1)).findById(productId);
    }

    @Test
    void findById_WhenProductNotExists_ShouldReturnEmpty() {
        // Given
        Long productId = 1L;
        when(productRepository.findById(productId)).thenReturn(Optional.empty());

        // When
        Optional<Product> result = productService.findById(productId);

        // Then
        assertFalse(result.isPresent());
        verify(productRepository, times(1)).findById(productId);
    }
}
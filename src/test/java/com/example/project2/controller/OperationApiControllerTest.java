package com.example.project2.controller;

import com.example.project2.model.OperationModel;
import com.example.project2.model.UserModel;
import com.example.project2.model.CategoryModel;
import com.example.project2.service.OperationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OperationApiControllerTest {

    @Mock
    private OperationService operationService;

    @InjectMocks
    private OperationApiController operationApiController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void getAllOperations() {
        // Given
        UserModel user = new UserModel();
        user.setId(1L);
        user.setUsername("testuser");
        user.setEmail("test@example.com");

        CategoryModel category = new CategoryModel();
        category.setId(1L);
        category.setName("Test Category");
        category.setOperationType(CategoryModel.OperationType.INCOME);

        OperationModel operation1 = new OperationModel();
        operation1.setId(1L);
        operation1.setAmount(new BigDecimal("100.50"));
        operation1.setDate(LocalDate.of(2025, 9, 17));
        operation1.setDescription("Test operation 1");
        operation1.setUser(user);
        operation1.setCategory(category);

        OperationModel operation2 = new OperationModel();
        operation2.setId(2L);
        operation2.setAmount(new BigDecimal("200.75"));
        operation2.setDate(LocalDate.of(2025, 9, 18));
        operation2.setDescription("Test operation 2");
        operation2.setUser(user);
        operation2.setCategory(category);

        List<OperationModel> operations = Arrays.asList(operation1, operation2);
        when(operationService.findAllOperations()).thenReturn(operations);

        // When
        List<OperationModel> result = operationApiController.getAllOperations();

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("100.50", result.get(0).getAmount().toString());
        assertEquals("200.75", result.get(1).getAmount().toString());
        verify(operationService, times(1)).findAllOperations();
    }

    @Test
    void getOperationById() {
        // Given
        UserModel user = new UserModel();
        user.setId(1L);
        user.setUsername("testuser");
        user.setEmail("test@example.com");

        CategoryModel category = new CategoryModel();
        category.setId(1L);
        category.setName("Test Category");
        category.setOperationType(CategoryModel.OperationType.INCOME);

        OperationModel operation = new OperationModel();
        operation.setId(1L);
        operation.setAmount(new BigDecimal("100.50"));
        operation.setDate(LocalDate.of(2025, 9, 17));
        operation.setDescription("Test operation");
        operation.setUser(user);
        operation.setCategory(category);
        
        when(operationService.findOperationById(1L)).thenReturn(Optional.of(operation));

        // When
        OperationModel result = operationApiController.getOperationById(1L);

        // Then
        assertNotNull(result);
        assertEquals("100.50", result.getAmount().toString());
        assertEquals("Test operation", result.getDescription());
        verify(operationService, times(1)).findOperationById(1L);
    }

    @Test
    void getOperationById_NotFound() {
        // Given
        when(operationService.findOperationById(1L)).thenReturn(Optional.empty());

        // When
        OperationModel result = operationApiController.getOperationById(1L);

        // Then
        assertNull(result);
        verify(operationService, times(1)).findOperationById(1L);
    }

    @Test
    void createOperation() {
        // Given
        UserModel user = new UserModel();
        user.setId(1L);
        user.setUsername("testuser");
        user.setEmail("test@example.com");

        CategoryModel category = new CategoryModel();
        category.setId(1L);
        category.setName("Test Category");
        category.setOperationType(CategoryModel.OperationType.INCOME);

        OperationModel inputOperation = new OperationModel();
        inputOperation.setAmount(new BigDecimal("100.50"));
        inputOperation.setDate(LocalDate.of(2025, 9, 17));
        inputOperation.setDescription("Test operation");
        inputOperation.setUser(user);
        inputOperation.setCategory(category);

        OperationModel savedOperation = new OperationModel();
        savedOperation.setId(1L);
        savedOperation.setAmount(new BigDecimal("100.50"));
        savedOperation.setDate(LocalDate.of(2025, 9, 17));
        savedOperation.setDescription("Test operation");
        savedOperation.setUser(user);
        savedOperation.setCategory(category);

        when(operationService.createOperation(inputOperation)).thenReturn(savedOperation);

        // When
        OperationModel result = operationApiController.createOperation(inputOperation);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("100.50", result.getAmount().toString());
        verify(operationService, times(1)).createOperation(inputOperation);
    }

    @Test
    void updateOperation() {
        // Given
        UserModel user = new UserModel();
        user.setId(1L);
        user.setUsername("testuser");
        user.setEmail("test@example.com");

        CategoryModel category = new CategoryModel();
        category.setId(1L);
        category.setName("Test Category");
        category.setOperationType(CategoryModel.OperationType.INCOME);

        OperationModel inputOperation = new OperationModel();
        inputOperation.setAmount(new BigDecimal("200.75"));
        inputOperation.setDate(LocalDate.of(2025, 9, 18));
        inputOperation.setDescription("Updated operation");
        inputOperation.setUser(user);
        inputOperation.setCategory(category);

        OperationModel updatedOperation = new OperationModel();
        updatedOperation.setId(1L);
        updatedOperation.setAmount(new BigDecimal("200.75"));
        updatedOperation.setDate(LocalDate.of(2025, 9, 18));
        updatedOperation.setDescription("Updated operation");
        updatedOperation.setUser(user);
        updatedOperation.setCategory(category);

        when(operationService.updateOperation(inputOperation)).thenReturn(updatedOperation);

        // When
        OperationModel result = operationApiController.updateOperation(1L, inputOperation);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("200.75", result.getAmount().toString());
        verify(operationService, times(1)).updateOperation(inputOperation);
    }

    @Test
    void deleteOperation() {
        // When
        operationApiController.deleteOperation(1L);

        // Then
        verify(operationService, times(1)).deleteOperation(1L);
    }
}
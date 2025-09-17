package com.example.project2.controller;

import com.example.project2.model.CategoryModel;
import com.example.project2.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v1/api/category")
@Tag(name = "API категорий", description = "Операции над категориями")
public class CategoryApiController {

    @Qualifier("categoryServiceImpl")
    @Autowired
    private CategoryService categoryService;

    @GetMapping
    @Operation(summary = "Получить все категории", description = "Возвращает список всех категорий")
    @ApiResponse(responseCode = "200", description = "Успешная операция", 
                 content = @Content(array = @ArraySchema(schema = @Schema(implementation = CategoryModel.class))))
    public List<CategoryModel> getAllCategories() {
        return categoryService.findAllCategories();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получить категорию по ID", description = "Возвращает категорию по её ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Категория найдена", 
                     content = @Content(schema = @Schema(implementation = CategoryModel.class))),
        @ApiResponse(responseCode = "404", description = "Категория не найдена")
    })
    public CategoryModel getCategoryById(@Parameter(description = "ID категории") @PathVariable Long id) {
        return categoryService.findCategoryById(id).orElse(null);
    }

    @PostMapping
    @Operation(summary = "Создать категорию", description = "Создает новую категорию")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Категория успешно создана", 
                     content = @Content(schema = @Schema(implementation = CategoryModel.class))),
        @ApiResponse(responseCode = "400", description = "Некорректные данные категории")
    })
    public CategoryModel createCategory(@RequestBody CategoryModel category) {
        return categoryService.createCategory(category);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Обновить категорию", description = "Обновляет существующую категорию по ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Категория успешно обновлена", 
                     content = @Content(schema = @Schema(implementation = CategoryModel.class))),
        @ApiResponse(responseCode = "404", description = "Категория не найдена"),
        @ApiResponse(responseCode = "400", description = "Некорректные данные категории")
    })
    public CategoryModel updateCategory(@Parameter(description = "ID категории для обновления") @PathVariable Long id, @RequestBody CategoryModel category) {
        category.setId(id);
        return categoryService.updateCategory(category);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Удалить категорию", description = "Удаляет категорию по ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Категория успешно удалена"),
        @ApiResponse(responseCode = "404", description = "Категория не найдена")
    })
    public void deleteCategory(@Parameter(description = "ID категории для удаления") @PathVariable Long id) {
        categoryService.deleteCategory(id);
    }
}
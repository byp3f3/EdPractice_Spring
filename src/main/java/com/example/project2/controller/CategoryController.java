package com.example.project2.controller;

import com.example.project2.model.CategoryModel;
import com.example.project2.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class CategoryController {

    @Qualifier("categoryServiceImpl")
    @Autowired
    private CategoryService categoryService;

    @GetMapping("/categories")
    public String getAllCategories(Model model) {
        List<CategoryModel> categories = categoryService.findAllCategories();
        model.addAttribute("categories", categories);
        model.addAttribute("category", new CategoryModel());
        return "categories";
    }

    @PostMapping("/categories")
    public String addCategory(@Valid @ModelAttribute CategoryModel category, BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            System.out.println("Validation errors: " + bindingResult.getAllErrors());
            List<CategoryModel> categories = categoryService.findAllCategories();
            model.addAttribute("categories", categories);
            model.addAttribute("category", category);
            return "categories";
        }
        categoryService.createCategory(category);
        return "redirect:/categories";
    }

    @GetMapping("/categories/edit/{id}")
    public String editCategory(@PathVariable Long id, Model model) {
        CategoryModel category = categoryService.findCategoryById(id).orElse(null);
        model.addAttribute("category", category);
        return "editCategory";
    }

    @PostMapping("/categories/update")
    public String updateCategory(@Valid @ModelAttribute CategoryModel category, BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            System.out.println("Validation errors: " + bindingResult.getAllErrors());
            model.addAttribute("category", category);
            return "editCategory";
        }
        categoryService.updateCategory(category);
        return "redirect:/categories";
    }

    @GetMapping("/categories/delete/{id}")
    public String deleteCategory(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return "redirect:/categories";
    }
}
package com.example.project2.controller;

import com.example.project2.entity.Category;
import com.example.project2.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@Controller
@RequestMapping("/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public String listCategories(Model model, Authentication authentication) {
        model.addAttribute("categories", categoryService.findAll());
        // Add authentication attributes
        if (authentication != null && authentication.isAuthenticated()) {
            model.addAttribute("isLoggedIn", true);
            model.addAttribute("userRole", authentication.getAuthorities().iterator().next().getAuthority());
        } else {
            model.addAttribute("isLoggedIn", false);
        }
        return "categories/list";
    }

    @GetMapping("/create")
    public String createCategoryForm(Model model, Authentication authentication) {
        model.addAttribute("category", new Category());
        // Add authentication attributes
        if (authentication != null && authentication.isAuthenticated()) {
            model.addAttribute("isLoggedIn", true);
            model.addAttribute("userRole", authentication.getAuthorities().iterator().next().getAuthority());
        } else {
            model.addAttribute("isLoggedIn", false);
        }
        return "categories/create";
    }

    @PostMapping("/create")
    public String createCategory(@Valid @ModelAttribute("category") Category category, BindingResult bindingResult, Model model, Authentication authentication) {
        if (bindingResult.hasErrors()) {
            // Add authentication attributes
            if (authentication != null && authentication.isAuthenticated()) {
                model.addAttribute("isLoggedIn", true);
                model.addAttribute("userRole", authentication.getAuthorities().iterator().next().getAuthority());
            } else {
                model.addAttribute("isLoggedIn", false);
            }
            return "categories/create";
        }

        // Check if category with this name already exists
        if (categoryService.findByName(category.getName()).isPresent()) {
            model.addAttribute("errorMessage", "Категория с таким именем уже существует");
            // Add authentication attributes
            if (authentication != null && authentication.isAuthenticated()) {
                model.addAttribute("isLoggedIn", true);
                model.addAttribute("userRole", authentication.getAuthorities().iterator().next().getAuthority());
            } else {
                model.addAttribute("isLoggedIn", false);
            }
            return "categories/create";
        }

        categoryService.save(category);
        return "redirect:/categories?success";
    }

    @GetMapping("/edit/{id}")
    public String editCategoryForm(@PathVariable Long id, Model model, Authentication authentication) {
        Optional<Category> category = categoryService.findById(id);
        if (category.isPresent()) {
            model.addAttribute("category", category.get());
            // Add authentication attributes
            if (authentication != null && authentication.isAuthenticated()) {
                model.addAttribute("isLoggedIn", true);
                model.addAttribute("userRole", authentication.getAuthorities().iterator().next().getAuthority());
            } else {
                model.addAttribute("isLoggedIn", false);
            }
            return "categories/edit";
        } else {
            return "redirect:/categories?error";
        }
    }

    @PostMapping("/edit/{id}")
    public String editCategory(@PathVariable Long id, @Valid @ModelAttribute("category") Category category, 
                              BindingResult bindingResult, Model model, Authentication authentication) {
        if (bindingResult.hasErrors()) {
            // Add authentication attributes
            if (authentication != null && authentication.isAuthenticated()) {
                model.addAttribute("isLoggedIn", true);
                model.addAttribute("userRole", authentication.getAuthorities().iterator().next().getAuthority());
            } else {
                model.addAttribute("isLoggedIn", false);
            }
            return "categories/edit";
        }

        category.setId(id);
        categoryService.save(category);
        return "redirect:/categories?success";
    }

    @GetMapping("/delete/{id}")
    public String deleteCategory(@PathVariable Long id, Authentication authentication) {
        categoryService.deleteById(id);
        return "redirect:/categories?success";
    }
}
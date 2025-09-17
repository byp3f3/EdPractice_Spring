package com.example.project2.controller;

import com.example.project2.model.OperationModel;
import com.example.project2.model.CategoryModel;
import com.example.project2.model.UserModel;
import com.example.project2.service.OperationService;
import com.example.project2.service.CategoryService;
import com.example.project2.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class OperationController {

    @Qualifier("operationServiceImpl")
    @Autowired
    private OperationService operationService;
    
    @Qualifier("categoryServiceImpl")
    @Autowired
    private CategoryService categoryService;
    
    @Qualifier("userServiceImpl")
    @Autowired
    private UserService userService;

    @GetMapping("/operations")
    public String getAllOperations(Model model) {
        List<OperationModel> operations = operationService.findAllOperations();
        List<CategoryModel> categories = categoryService.findAllCategories();
        List<UserModel> users = userService.findAllUsers();
        model.addAttribute("operations", operations);
        model.addAttribute("categories", categories);
        model.addAttribute("users", users);
        model.addAttribute("operation", new OperationModel());
        return "operations";
    }

    @PostMapping("/operations")
    public String addOperation(@Valid @ModelAttribute OperationModel operation, BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            System.out.println("Validation errors: " + bindingResult.getAllErrors());
            List<OperationModel> operations = operationService.findAllOperations();
            List<CategoryModel> categories = categoryService.findAllCategories();
            List<UserModel> users = userService.findAllUsers();
            model.addAttribute("operations", operations);
            model.addAttribute("categories", categories);
            model.addAttribute("users", users);
            model.addAttribute("operation", operation);
            return "operations";
        }
        operationService.createOperation(operation);
        return "redirect:/operations";
    }

    @GetMapping("/operations/edit/{id}")
    public String editOperation(@PathVariable Long id, Model model) {
        OperationModel operation = operationService.findOperationById(id).orElse(null);
        List<CategoryModel> categories = categoryService.findAllCategories();
        List<UserModel> users = userService.findAllUsers();
        model.addAttribute("operation", operation);
        model.addAttribute("categories", categories);
        model.addAttribute("users", users);
        return "editOperation";
    }

    @PostMapping("/operations/update")
    public String updateOperation(@Valid @ModelAttribute OperationModel operation, BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            System.out.println("Validation errors: " + bindingResult.getAllErrors());
            List<OperationModel> operations = operationService.findAllOperations();
            List<CategoryModel> categories = categoryService.findAllCategories();
            List<UserModel> users = userService.findAllUsers();
            model.addAttribute("operations", operations);
            model.addAttribute("categories", categories);
            model.addAttribute("users", users);
            model.addAttribute("operation", operation);
            return "operations";
        }
        operationService.updateOperation(operation);
        return "redirect:/operations";
    }

    @GetMapping("/operations/delete/{id}")
    public String deleteOperation(@PathVariable Long id) {
        operationService.deleteOperation(id);
        return "redirect:/operations";
    }
}
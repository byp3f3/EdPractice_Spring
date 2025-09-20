package com.example.project2.controller;

import com.example.project2.entity.Category;
import com.example.project2.entity.Product;
import com.example.project2.service.CategoryService;
import com.example.project2.service.OrderService;
import com.example.project2.service.ProductService;
import com.example.project2.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class HomeController {
    
    private static final Logger logger = LoggerFactory.getLogger(HomeController.class);

    private final CategoryService categoryService;
    private final ProductService productService;
    private final UserService userService;
    private final OrderService orderService;

    public HomeController(CategoryService categoryService, ProductService productService, UserService userService, OrderService orderService) {
        this.categoryService = categoryService;
        this.productService = productService;
        this.userService = userService;
        this.orderService = orderService;
    }

    @GetMapping("/")
    public String home(@RequestParam(required = false) String search,
                      @RequestParam(required = false) Long category,
                      Model model, Authentication authentication) {
        // Add user role information to model
        if (authentication != null && authentication.isAuthenticated()) {
            model.addAttribute("isLoggedIn", true);
            String userRole = authentication.getAuthorities().iterator().next().getAuthority();
            model.addAttribute("userRole", userRole);
            
            // Provide different views based on user role
            if ("ROLE_ADMIN".equals(userRole)) {
                // For admin, show admin dashboard
                long userCount = userService.countAllUsers();
                long productCount = productService.count();
                long orderCount = orderService.count();
                double totalRevenue = orderService.getTotalRevenue();
                
                logger.info("Admin dashboard data - Users: {}, Products: {}, Orders: {}, Revenue: {}", 
                           userCount, productCount, orderCount, totalRevenue);
                
                model.addAttribute("userCount", userCount);
                model.addAttribute("productCount", productCount);
                model.addAttribute("orderCount", orderCount);
                model.addAttribute("totalRevenue", totalRevenue);
                return "admin/dashboard";
            } else if ("ROLE_MANAGER".equals(userRole)) {
                // For manager, show manager dashboard
                long productCount = productService.count();
                long orderCount = orderService.count();
                double totalRevenue = orderService.getTotalRevenue();
                
                logger.info("Manager dashboard data - Products: {}, Orders: {}, Revenue: {}", 
                           productCount, orderCount, totalRevenue);
                
                model.addAttribute("productCount", productCount);
                model.addAttribute("orderCount", orderCount);
                model.addAttribute("totalRevenue", totalRevenue);
                return "manager/dashboard";
            } else {
                // For regular users, show catalog with search and filtering
                List<Category> categories = categoryService.findAll();
                List<Product> products;
                
                // Apply search and filtering
                if (search != null && !search.isEmpty()) {
                    products = productService.searchByName(search);
                } else if (category != null) {
                    products = productService.findByCategoryId(category);
                } else {
                    products = productService.findAllWithImagesAndAttributes();
                }
                
                model.addAttribute("categories", categories);
                model.addAttribute("products", products);
                model.addAttribute("searchQuery", search);
                model.addAttribute("selectedCategory", category);
                return "user/catalog";
            }
        } else {
            // For guests, show catalog with search and filtering
            List<Category> categories = categoryService.findAll();
            List<Product> products;
            
            // Apply search and filtering
            if (search != null && !search.isEmpty()) {
                products = productService.searchByName(search);
            } else if (category != null) {
                products = productService.findByCategoryId(category);
            } else {
                products = productService.findAllWithImagesAndAttributes();
            }
            
            model.addAttribute("categories", categories);
            model.addAttribute("products", products);
            model.addAttribute("searchQuery", search);
            model.addAttribute("selectedCategory", category);
            return "user/catalog";
        }
    }
}
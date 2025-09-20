package com.example.project2.controller.api;

import com.example.project2.entity.Category;
import com.example.project2.entity.Product;
import com.example.project2.service.CategoryService;
import com.example.project2.service.OrderService;
import com.example.project2.service.ProductService;
import com.example.project2.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class HomeRestController {

    private final CategoryService categoryService;
    private final ProductService productService;
    private final UserService userService;
    private final OrderService orderService;

    public HomeRestController(CategoryService categoryService, ProductService productService, 
                              UserService userService, OrderService orderService) {
        this.categoryService = categoryService;
        this.productService = productService;
        this.userService = userService;
        this.orderService = orderService;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> getDashboardData(Authentication authentication) {
        Map<String, Object> response = new HashMap<>();

        if (authentication != null && authentication.isAuthenticated()) {
            String userRole = authentication.getAuthorities().iterator().next().getAuthority();
            
            if ("ROLE_ADMIN".equals(userRole)) {
                // For admin, return admin dashboard data
                long userCount = userService.countAllUsers();
                long productCount = productService.count();
                long orderCount = orderService.count();
                double totalRevenue = orderService.getTotalRevenue();
                
                response.put("userRole", "admin");
                response.put("userCount", userCount);
                response.put("productCount", productCount);
                response.put("orderCount", orderCount);
                response.put("totalRevenue", totalRevenue);
                
                return ResponseEntity.ok(response);
            } else if ("ROLE_MANAGER".equals(userRole)) {
                // For manager, return manager dashboard data
                long productCount = productService.count();
                long orderCount = orderService.count();
                double totalRevenue = orderService.getTotalRevenue();
                
                response.put("userRole", "manager");
                response.put("productCount", productCount);
                response.put("orderCount", orderCount);
                response.put("totalRevenue", totalRevenue);
                
                return ResponseEntity.ok(response);
            }
        }
        
        response.put("userRole", "user");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/catalog")
    public ResponseEntity<Map<String, Object>> getCatalog(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long category) {
        
        Map<String, Object> response = new HashMap<>();
        
        // Get all categories
        List<Category> categories = categoryService.findAll();
        
        // Get products based on search and filtering
        List<Product> products;
        if (search != null && !search.isEmpty()) {
            products = productService.searchByName(search);
        } else if (category != null) {
            products = productService.findByCategoryId(category);
        } else {
            products = productService.findAllWithImagesAndAttributes();
        }
        
        response.put("categories", categories);
        response.put("products", products);
        response.put("searchQuery", search);
        response.put("selectedCategory", category);
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("userCount", userService.countAllUsers());
        stats.put("productCount", productService.count());
        stats.put("orderCount", orderService.count());
        stats.put("totalRevenue", orderService.getTotalRevenue());
        return ResponseEntity.ok(stats);
    }
}
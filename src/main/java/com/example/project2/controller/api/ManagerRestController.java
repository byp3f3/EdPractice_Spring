package com.example.project2.controller.api;

import com.example.project2.entity.Category;
import com.example.project2.entity.Order;
import com.example.project2.entity.Product;
import com.example.project2.service.CategoryService;
import com.example.project2.service.OrderService;
import com.example.project2.service.ProductService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/manager")
public class ManagerRestController {

    private final ProductService productService;
    private final CategoryService categoryService;
    private final OrderService orderService;

    public ManagerRestController(ProductService productService, CategoryService categoryService, OrderService orderService) {
        this.productService = productService;
        this.categoryService = categoryService;
        this.orderService = orderService;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> dashboard(Authentication authentication) {
        Map<String, Object> response = new HashMap<>();
        
        if (!isManager(authentication)) {
            response.put("success", false);
            response.put("message", "Недостаточно прав");
            return ResponseEntity.status(403).body(response);
        }
        
        try {
            // Add analytics data here
            long totalProducts = productService.count();
            long totalOrders = orderService.count();
            double totalRevenue = orderService.getTotalRevenue();
            
            response.put("success", true);
            response.put("productCount", totalProducts);
            response.put("orderCount", totalOrders);
            response.put("totalRevenue", totalRevenue);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Ошибка при загрузке аналитики: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // Product management
    @GetMapping("/products")
    public ResponseEntity<List<Product>> listProducts(@RequestParam(required = false) String search, 
                                                     Authentication authentication) {
        if (!isManager(authentication)) {
            return ResponseEntity.status(403).build();
        }
        
        List<Product> products;
        if (search != null && !search.isEmpty()) {
            // Filter products by name
            List<Product> allProducts = productService.findAll();
            products = allProducts.stream()
                    .filter(product -> product.getName().toLowerCase().contains(search.toLowerCase()))
                    .collect(Collectors.toList());
        } else {
            products = productService.findAll();
        }
        
        return ResponseEntity.ok(products);
    }

    // Category management
    @GetMapping("/categories")
    public ResponseEntity<List<Category>> listCategories(@RequestParam(required = false) String search, 
                                                        Authentication authentication) {
        if (!isManager(authentication)) {
            return ResponseEntity.status(403).build();
        }
        
        List<Category> categories;
        if (search != null && !search.isEmpty()) {
            // Filter categories by name
            List<Category> allCategories = categoryService.findAll();
            categories = allCategories.stream()
                    .filter(category -> category.getName().toLowerCase().contains(search.toLowerCase()))
                    .collect(Collectors.toList());
        } else {
            categories = categoryService.findAll();
        }
        
        return ResponseEntity.ok(categories);
    }

    // Order management
    @GetMapping("/orders")
    public ResponseEntity<List<Order>> listAllOrders(@RequestParam(required = false) String search, 
                                                    Authentication authentication) {
        if (!isManager(authentication)) {
            return ResponseEntity.status(403).build();
        }
        
        List<Order> orders;
        if (search != null && !search.isEmpty()) {
            // Filter orders by user email
            List<Order> allOrders = orderService.findAll();
            orders = allOrders.stream()
                    .filter(order -> order.getUser().getEmail().toLowerCase().contains(search.toLowerCase()))
                    .collect(Collectors.toList());
        } else {
            orders = orderService.findAll();
        }
        
        return ResponseEntity.ok(orders);
    }

    @PutMapping("/orders/{id}/status")
    public ResponseEntity<Map<String, Object>> updateOrderStatus(@PathVariable Long id, 
                                                                @RequestParam String status,
                                                                Authentication authentication) {
        Map<String, Object> response = new HashMap<>();
        
        if (!isManager(authentication)) {
            response.put("success", false);
            response.put("message", "Недостаточно прав");
            return ResponseEntity.status(403).body(response);
        }
        
        try {
            Order updatedOrder = orderService.updateOrderStatus(id, status);
            response.put("success", true);
            response.put("message", "Статус заказа обновлен");
            response.put("order", updatedOrder);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Ошибка при обновлении статуса: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    private boolean isManager(Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()) {
            String userRole = authentication.getAuthorities().iterator().next().getAuthority();
            return "ROLE_MANAGER".equals(userRole) || "ROLE_ADMIN".equals(userRole);
        }
        return false;
    }
}
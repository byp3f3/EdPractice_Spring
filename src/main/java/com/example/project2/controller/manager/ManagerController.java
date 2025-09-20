package com.example.project2.controller.manager;

import com.example.project2.entity.Category;
import com.example.project2.entity.Order;
import com.example.project2.entity.Product;
import com.example.project2.service.CategoryService;
import com.example.project2.service.OrderService;
import com.example.project2.service.ProductService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/manager")
public class ManagerController {

    private final ProductService productService;
    private final CategoryService categoryService;
    private final OrderService orderService;

    public ManagerController(ProductService productService, CategoryService categoryService, OrderService orderService) {
        this.productService = productService;
        this.categoryService = categoryService;
        this.orderService = orderService;
    }

    @GetMapping
    public String dashboard(Model model, Authentication authentication) {
        try {
            // Add analytics data here
            long totalProducts = productService.count();
            long totalOrders = orderService.count();
            double totalRevenue = orderService.getTotalRevenue();
            
            model.addAttribute("productCount", totalProducts);
            model.addAttribute("orderCount", totalOrders);
            model.addAttribute("totalRevenue", totalRevenue);
            
            // Add authentication attributes
            if (authentication != null && authentication.isAuthenticated()) {
                model.addAttribute("isLoggedIn", true);
                model.addAttribute("userRole", authentication.getAuthorities().iterator().next().getAuthority());
            } else {
                model.addAttribute("isLoggedIn", false);
            }
        } catch (Exception e) {
            model.addAttribute("error", "Ошибка при загрузке аналитики: " + e.getMessage());
        }
        
        return "manager/dashboard";
    }

    // Product management
    @GetMapping("/products")
    public String listProducts(Model model, Authentication authentication,
                              @RequestParam(required = false) String search) {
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
        
        model.addAttribute("products", products);
        model.addAttribute("searchQuery", search);
        
        // Add authentication attributes
        if (authentication != null && authentication.isAuthenticated()) {
            model.addAttribute("isLoggedIn", true);
            model.addAttribute("userRole", authentication.getAuthorities().iterator().next().getAuthority());
        } else {
            model.addAttribute("isLoggedIn", false);
        }
        
        return "manager/products/list";
    }

    // Category management
    @GetMapping("/categories")
    public String listCategories(Model model, Authentication authentication,
                                @RequestParam(required = false) String search) {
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
        
        model.addAttribute("categories", categories);
        model.addAttribute("searchQuery", search);
        
        // Add authentication attributes
        if (authentication != null && authentication.isAuthenticated()) {
            model.addAttribute("isLoggedIn", true);
            model.addAttribute("userRole", authentication.getAuthorities().iterator().next().getAuthority());
        } else {
            model.addAttribute("isLoggedIn", false);
        }
        
        return "manager/categories/list";
    }

    // Order management
    @GetMapping("/orders")
    public String listAllOrders(Model model, Authentication authentication,
                               @RequestParam(required = false) String search) {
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
        
        model.addAttribute("orders", orders);
        model.addAttribute("searchQuery", search);
        
        // Add authentication attributes
        if (authentication != null && authentication.isAuthenticated()) {
            model.addAttribute("isLoggedIn", true);
            model.addAttribute("userRole", authentication.getAuthorities().iterator().next().getAuthority());
        } else {
            model.addAttribute("isLoggedIn", false);
        }
        
        return "manager/orders/list";
    }

    @PostMapping("/orders/{id}/status")
    public String updateOrderStatus(@PathVariable Long id, @RequestParam String status) {
        // The status parameter will already be in English format from the select options
        orderService.updateOrderStatus(id, status);
        return "redirect:/manager/orders";
    }
}
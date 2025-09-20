package com.example.project2.controller.admin;

import com.example.project2.entity.Order;
import com.example.project2.service.OrderService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin/orders")
public class AdminOrderController {

    private final OrderService orderService;

    public AdminOrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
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
        
        return "admin/orders/list";
    }

    @PostMapping("/{id}/status")
    public String updateOrderStatus(@PathVariable Long id, @RequestParam String status) {
        // The status parameter will already be in English format from the select options
        orderService.updateOrderStatus(id, status);
        return "redirect:/admin/orders";
    }
}
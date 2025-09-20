package com.example.project2.controller;

import com.example.project2.entity.Order;
import com.example.project2.entity.User;
import com.example.project2.service.OrderService;
import com.example.project2.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;
    private final UserService userService;

    public OrderController(OrderService orderService, UserService userService) {
        this.orderService = orderService;
        this.userService = userService;
    }

    @GetMapping
    public String listOrders(Authentication authentication, Model model) {
        if (authentication != null && authentication.isAuthenticated()) {
            String email = authentication.getName();
            User user = userService.findByEmail(email);
            if (user != null) {
                List<Order> orders = orderService.getOrdersByUser(user);
                model.addAttribute("orders", orders);
                model.addAttribute("isLoggedIn", true);
                model.addAttribute("userRole", "ROLE_" + user.getRole().getName().toUpperCase());
                return "orders/list";
            }
        }
        return "redirect:/login";
    }

    @GetMapping("/{id}")
    public String viewOrder(@PathVariable Long id, Authentication authentication, Model model) {
        if (authentication != null && authentication.isAuthenticated()) {
            String email = authentication.getName();
            User user = userService.findByEmail(email);
            if (user != null) {
                Optional<Order> orderOptional = orderService.findById(id);
                if (orderOptional.isPresent()) {
                    Order order = orderOptional.get();
                    // Check if user owns this order or is admin/manager
                    if (order.getUser().getId().equals(user.getId()) || 
                        user.getRole().getName().equals("admin") || 
                        user.getRole().getName().equals("manager")) {
                        model.addAttribute("order", order);
                        model.addAttribute("isLoggedIn", true);
                        model.addAttribute("userRole", "ROLE_" + user.getRole().getName().toUpperCase());
                        return "orders/view";
                    }
                }
            }
        }
        return "redirect:/orders";
    }

    @GetMapping("/checkout")
    public String checkoutForm(Authentication authentication, Model model) {
        if (authentication != null && authentication.isAuthenticated()) {
            model.addAttribute("isLoggedIn", true);
            // Get user role
            String email = authentication.getName();
            User user = userService.findByEmail(email);
            if (user != null) {
                model.addAttribute("userRole", "ROLE_" + user.getRole().getName().toUpperCase());
            }
            return "orders/checkout";
        }
        return "redirect:/login";
    }

    @PostMapping("/checkout")
    public String checkout(@RequestParam String address, 
                          @RequestParam String phone,
                          Authentication authentication, 
                          Model model) {
        if (authentication != null && authentication.isAuthenticated()) {
            String email = authentication.getName();
            User user = userService.findByEmail(email);
            if (user != null) {
                Order order = orderService.createOrder(user, address, phone);
                return "redirect:/orders/" + order.getId();
            }
        }
        return "redirect:/login";
    }

    @PostMapping("/checkout/from-cart")
    public String checkoutFromCart(Authentication authentication, Model model) {
        if (authentication != null && authentication.isAuthenticated()) {
            String email = authentication.getName();
            User user = userService.findByEmail(email);
            if (user != null) {
                Order order = orderService.createOrderFromCart(user);
                return "redirect:/orders/" + order.getId();
            }
        }
        return "redirect:/login";
    }
    
    @PostMapping("/{id}/cancel")
    public String cancelOrder(@PathVariable Long id, Authentication authentication, 
                             RedirectAttributes redirectAttributes) {
        if (authentication != null && authentication.isAuthenticated()) {
            String email = authentication.getName();
            User user = userService.findByEmail(email);
            if (user != null) {
                Optional<Order> orderOptional = orderService.findById(id);
                if (orderOptional.isPresent()) {
                    Order order = orderOptional.get();
                    // Check if user owns this order
                    if (order.getUser().getId().equals(user.getId())) {
                        // Check if order can be cancelled (only PENDING orders)
                        if (order.getStatus() == Order.OrderStatus.PENDING) {
                            orderService.updateOrderStatus(id, Order.OrderStatus.CANCELLED);
                            redirectAttributes.addFlashAttribute("message", "Заказ успешно отменен");
                        } else {
                            redirectAttributes.addFlashAttribute("error", "Заказ не может быть отменен в текущем статусе");
                        }
                        return "redirect:/orders/" + id;
                    }
                }
            }
        }
        return "redirect:/orders";
    }
}
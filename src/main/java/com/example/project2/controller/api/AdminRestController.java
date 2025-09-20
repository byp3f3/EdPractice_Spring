package com.example.project2.controller.api;

import com.example.project2.entity.Order;
import com.example.project2.entity.Role;
import com.example.project2.entity.User;
import com.example.project2.service.OrderService;
import com.example.project2.service.RoleService;
import com.example.project2.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
public class AdminRestController {

    private final UserService userService;
    private final RoleService roleService;
    private final OrderService orderService;

    public AdminRestController(UserService userService, RoleService roleService, OrderService orderService) {
        this.userService = userService;
        this.roleService = roleService;
        this.orderService = orderService;
    }

    @GetMapping("/users")
    public ResponseEntity<List<User>> listUsers(@RequestParam(required = false) String search, 
                                               Authentication authentication) {
        if (!isAdmin(authentication)) {
            return ResponseEntity.status(403).build();
        }
        
        List<User> users;
        if (search != null && !search.isEmpty()) {
            // Filter users by email or name
            List<User> allUsers = userService.findAll();
            users = allUsers.stream()
                    .filter(user -> user.getEmail().toLowerCase().contains(search.toLowerCase()) ||
                                   (user.getFirstName() != null && user.getFirstName().toLowerCase().contains(search.toLowerCase())) ||
                                   (user.getLastName() != null && user.getLastName().toLowerCase().contains(search.toLowerCase())))
                    .collect(Collectors.toList());
        } else {
            users = userService.findAll();
        }
        
        return ResponseEntity.ok(users);
    }

    @PutMapping("/users/{id}/role")
    public ResponseEntity<Map<String, Object>> updateUserRole(@PathVariable Long id, 
                                                             @RequestParam Long roleId, 
                                                             Authentication authentication) {
        Map<String, Object> response = new HashMap<>();
        
        if (!isAdmin(authentication)) {
            response.put("success", false);
            response.put("message", "Недостаточно прав");
            return ResponseEntity.status(403).body(response);
        }
        
        try {
            // Check if the user is trying to change their own role
            if (authentication != null && authentication.isAuthenticated()) {
                String currentEmail = authentication.getName();
                User user = userService.findById(id).orElse(null);
                
                if (user != null && user.getEmail().equals(currentEmail)) {
                    response.put("success", false);
                    response.put("message", "Вы не можете изменить свою собственную роль");
                    return ResponseEntity.badRequest().body(response);
                }
            }
            
            userService.updateUserRole(id, roleId);
            response.put("success", true);
            response.put("message", "Роль пользователя обновлена");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Ошибка при обновлении роли: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<Map<String, Object>> deleteUser(@PathVariable Long id, 
                                                         Authentication authentication) {
        Map<String, Object> response = new HashMap<>();
        
        if (!isAdmin(authentication)) {
            response.put("success", false);
            response.put("message", "Недостаточно прав");
            return ResponseEntity.status(403).body(response);
        }
        
        try {
            // Check if the user is trying to delete themselves
            if (authentication != null && authentication.isAuthenticated()) {
                String currentEmail = authentication.getName();
                User user = userService.findById(id).orElse(null);
                
                if (user != null && user.getEmail().equals(currentEmail)) {
                    response.put("success", false);
                    response.put("message", "Вы не можете удалить самого себя");
                    return ResponseEntity.badRequest().body(response);
                }
            }
            
            userService.deleteUser(id);
            response.put("success", true);
            response.put("message", "Пользователь успешно удален");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Ошибка при удалении пользователя: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> dashboard(Authentication authentication) {
        Map<String, Object> response = new HashMap<>();
        
        if (!isAdmin(authentication)) {
            response.put("success", false);
            response.put("message", "Недостаточно прав");
            return ResponseEntity.status(403).body(response);
        }
        
        try {
            // Add analytics data here
            long totalUsers = userService.countAllUsers();
            long totalOrders = orderService.count();
            double totalRevenue = orderService.getTotalRevenue();
            
            response.put("success", true);
            response.put("userCount", totalUsers);
            response.put("orderCount", totalOrders);
            response.put("totalRevenue", totalRevenue);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Ошибка при загрузке аналитики: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/orders")
    public ResponseEntity<List<Order>> listAllOrders(@RequestParam(required = false) String search, 
                                                     Authentication authentication) {
        if (!isAdmin(authentication)) {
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
        
        if (!isAdmin(authentication)) {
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

    @GetMapping("/roles")
    public ResponseEntity<List<Role>> getAllRoles(Authentication authentication) {
        if (!isAdmin(authentication)) {
            return ResponseEntity.status(403).build();
        }
        
        List<Role> roles = roleService.findAll();
        return ResponseEntity.ok(roles);
    }

    private boolean isAdmin(Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()) {
            String userRole = authentication.getAuthorities().iterator().next().getAuthority();
            return "ROLE_ADMIN".equals(userRole);
        }
        return false;
    }
}
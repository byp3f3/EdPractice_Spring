package com.example.project2.controller.api;

import com.example.project2.entity.Order;
import com.example.project2.entity.User;
import com.example.project2.service.OrderService;
import com.example.project2.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/orders")
public class OrderRestController {

    private final OrderService orderService;
    private final UserService userService;

    public OrderRestController(OrderService orderService, UserService userService) {
        this.orderService = orderService;
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<List<Order>> listOrders(Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()) {
            String email = authentication.getName();
            User user = userService.findByEmail(email);
            if (user != null) {
                List<Order> orders = orderService.getOrdersByUser(user);
                return ResponseEntity.ok(orders);
            }
        }
        return ResponseEntity.status(401).build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Order> viewOrder(@PathVariable Long id, Authentication authentication) {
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
                        return ResponseEntity.ok(order);
                    }
                }
            }
        }
        return ResponseEntity.status(403).build();
    }

    @PostMapping("/checkout")
    public ResponseEntity<Map<String, Object>> checkout(@RequestParam String address,
                                                        @RequestParam String phone,
                                                        Authentication authentication) {
        Map<String, Object> response = new HashMap<>();

        if (authentication != null && authentication.isAuthenticated()) {
            String email = authentication.getName();
            User user = userService.findByEmail(email);
            if (user != null) {
                try {
                    Order order = orderService.createOrder(user, address, phone);
                    response.put("success", true);
                    response.put("message", "Заказ успешно создан");
                    response.put("orderId", order.getId());
                    return ResponseEntity.ok(response);
                } catch (Exception e) {
                    response.put("success", false);
                    response.put("message", "Ошибка при создании заказа: " + e.getMessage());
                    return ResponseEntity.badRequest().body(response);
                }
            }
        }

        response.put("success", false);
        response.put("message", "Необходимо войти в систему");
        return ResponseEntity.badRequest().body(response);
    }

    @PostMapping("/checkout/from-cart")
    public ResponseEntity<Map<String, Object>> checkoutFromCart(Authentication authentication) {
        Map<String, Object> response = new HashMap<>();

        if (authentication != null && authentication.isAuthenticated()) {
            String email = authentication.getName();
            User user = userService.findByEmail(email);
            if (user != null) {
                try {
                    Order order = orderService.createOrderFromCart(user);
                    response.put("success", true);
                    response.put("message", "Заказ успешно создан");
                    response.put("orderId", order.getId());
                    return ResponseEntity.ok(response);
                } catch (Exception e) {
                    response.put("success", false);
                    response.put("message", "Ошибка при создании заказа: " + e.getMessage());
                    return ResponseEntity.badRequest().body(response);
                }
            }
        }

        response.put("success", false);
        response.put("message", "Необходимо войти в систему");
        return ResponseEntity.badRequest().body(response);
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<Map<String, Object>> cancelOrder(@PathVariable Long id,
                                                           Authentication authentication) {
        Map<String, Object> response = new HashMap<>();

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
                            response.put("success", true);
                            response.put("message", "Заказ успешно отменен");
                            return ResponseEntity.ok(response);
                        } else {
                            response.put("success", false);
                            response.put("message", "Заказ не может быть отменен в текущем статусе");
                            return ResponseEntity.badRequest().body(response);
                        }
                    }
                }
            }
        }

        response.put("success", false);
        response.put("message", "Необходимо войти в систему");
        return ResponseEntity.badRequest().body(response);
    }

    @GetMapping("/all")
    public ResponseEntity<List<Order>> getAllOrders(Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()) {
            String email = authentication.getName();
            User user = userService.findByEmail(email);
            if (user != null && (user.getRole().getName().equals("admin") ||
                                user.getRole().getName().equals("manager"))) {
                List<Order> orders = orderService.getAllOrders();
                return ResponseEntity.ok(orders);
            }
        }
        return ResponseEntity.status(403).build();
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<Map<String, Object>> updateOrderStatus(@PathVariable Long id,
                                                                 @RequestParam String status,
                                                                 Authentication authentication) {
        Map<String, Object> response = new HashMap<>();

        if (authentication != null && authentication.isAuthenticated()) {
            String email = authentication.getName();
            User user = userService.findByEmail(email);
            if (user != null && (user.getRole().getName().equals("admin") ||
                                user.getRole().getName().equals("manager"))) {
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
        }

        response.put("success", false);
        response.put("message", "Недостаточно прав");
        return ResponseEntity.badRequest().body(response);
    }
}
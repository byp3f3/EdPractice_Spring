package com.example.project2.controller.api;

import com.example.project2.entity.Cart;
import com.example.project2.entity.CartItem;
import com.example.project2.entity.Product;
import com.example.project2.entity.User;
import com.example.project2.service.CartService;
import com.example.project2.service.ProductService;
import com.example.project2.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/cart")
public class CartRestController {

    private final CartService cartService;
    private final ProductService productService;
    private final UserService userService;

    public CartRestController(CartService cartService, ProductService productService, UserService userService) {
        this.cartService = cartService;
        this.productService = productService;
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<Cart> getCart(Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()) {
            String email = authentication.getName();
            User user = userService.findByEmail(email);
            if (user != null) {
                Cart cart = cartService.getOrCreateCart(user);
                return ResponseEntity.ok(cart);
            }
        }
        return ResponseEntity.status(401).build();
    }

    @PostMapping("/add")
    public ResponseEntity<Map<String, Object>> addToCart(@RequestParam Long productId,
                                                        @RequestParam(defaultValue = "1") int quantity,
                                                        Authentication authentication) {
        Map<String, Object> response = new HashMap<>();

        if (authentication != null && authentication.isAuthenticated()) {
            String email = authentication.getName();
            User user = userService.findByEmail(email);
            if (user != null) {
                Optional<Product> productOptional = productService.findById(productId);
                if (productOptional.isPresent()) {
                    Product product = productOptional.get();
                    cartService.addItemToCart(user, product, quantity);

                    response.put("success", true);
                    response.put("message", "Товар добавлен в корзину");
                    return ResponseEntity.ok(response);
                } else {
                    response.put("success", false);
                    response.put("message", "Товар не найден");
                    return ResponseEntity.badRequest().body(response);
                }
            }
        }

        response.put("success", false);
        response.put("message", "Необходимо войти в систему");
        return ResponseEntity.badRequest().body(response);
    }

    @PutMapping("/update")
    public ResponseEntity<Map<String, Object>> updateCartItem(@RequestParam Long cartItemId,
                                                              @RequestParam int quantity,
                                                              Authentication authentication) {
        Map<String, Object> response = new HashMap<>();

        if (authentication != null && authentication.isAuthenticated()) {
            if (quantity <= 0) {
                response.put("success", false);
                response.put("message", "Количество должно быть больше 0");
                return ResponseEntity.badRequest().body(response);
            }

            try {
                cartService.updateItemQuantity(cartItemId, quantity);
                response.put("success", true);
                response.put("message", "Количество обновлено");
                return ResponseEntity.ok(response);
            } catch (Exception e) {
                response.put("success", false);
                response.put("message", "Ошибка при обновлении количества: " + e.getMessage());
                return ResponseEntity.badRequest().body(response);
            }
        }

        response.put("success", false);
        response.put("message", "Необходимо войти в систему");
        return ResponseEntity.badRequest().body(response);
    }

    @DeleteMapping("/remove/{cartItemId}")
    public ResponseEntity<Map<String, Object>> removeFromCart(@PathVariable Long cartItemId,
                                                              Authentication authentication) {
        Map<String, Object> response = new HashMap<>();

        if (authentication != null && authentication.isAuthenticated()) {
            try {
                cartService.removeItemFromCart(cartItemId);
                response.put("success", true);
                response.put("message", "Товар удален из корзины");
                return ResponseEntity.ok(response);
            } catch (Exception e) {
                response.put("success", false);
                response.put("message", "Ошибка при удалении товара: " + e.getMessage());
                return ResponseEntity.badRequest().body(response);
            }
        }

        response.put("success", false);
        response.put("message", "Необходимо войти в систему");
        return ResponseEntity.badRequest().body(response);
    }

    @DeleteMapping("/clear")
    public ResponseEntity<Map<String, Object>> clearCart(Authentication authentication) {
        Map<String, Object> response = new HashMap<>();

        if (authentication != null && authentication.isAuthenticated()) {
            String email = authentication.getName();
            User user = userService.findByEmail(email);
            if (user != null) {
                try {
                    cartService.clearCart(user);
                    response.put("success", true);
                    response.put("message", "Корзина очищена");
                    return ResponseEntity.ok(response);
                } catch (Exception e) {
                    response.put("success", false);
                    response.put("message", "Ошибка при очистке корзины: " + e.getMessage());
                    return ResponseEntity.badRequest().body(response);
                }
            }
        }

        response.put("success", false);
        response.put("message", "Необходимо войти в систему");
        return ResponseEntity.badRequest().body(response);
    }
}
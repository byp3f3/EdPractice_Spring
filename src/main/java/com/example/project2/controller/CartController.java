package com.example.project2.controller;

import com.example.project2.entity.Cart;
import com.example.project2.entity.CartItem;
import com.example.project2.entity.Product;
import com.example.project2.entity.User;
import com.example.project2.service.CartService;
import com.example.project2.service.ProductService;
import com.example.project2.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Controller
@RequestMapping("/cart")
public class CartController {

    private final CartService cartService;
    private final ProductService productService;
    private final UserService userService;

    public CartController(CartService cartService, ProductService productService, UserService userService) {
        this.cartService = cartService;
        this.productService = productService;
        this.userService = userService;
    }

    @GetMapping
    public String viewCart(Authentication authentication, Model model) {
        if (authentication != null && authentication.isAuthenticated()) {
            String email = authentication.getName();
            User user = userService.findByEmail(email);
            if (user != null) {
                Cart cart = cartService.getOrCreateCart(user);
                model.addAttribute("cart", cart);
                model.addAttribute("isLoggedIn", true);
                model.addAttribute("userRole", "ROLE_" + user.getRole().getName().toUpperCase());
                return "cart/view";
            }
        }
        return "redirect:/login";
    }

    @PostMapping("/add")
    @ResponseBody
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

    @PostMapping("/update")
    @ResponseBody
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

    @GetMapping("/remove")
    public String removeFromCart(@RequestParam Long cartItemId, Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()) {
            cartService.removeItemFromCart(cartItemId);
        }
        return "redirect:/cart";
    }
}
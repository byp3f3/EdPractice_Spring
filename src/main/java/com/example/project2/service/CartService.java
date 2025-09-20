package com.example.project2.service;

import com.example.project2.entity.Cart;
import com.example.project2.entity.CartItem;
import com.example.project2.entity.Product;
import com.example.project2.entity.User;
import java.util.Optional;

public interface CartService {
    Cart getOrCreateCart(User user);
    void addItemToCart(User user, Product product, Integer quantity);
    void updateItemQuantity(Long cartItemId, Integer quantity);
    void removeItemFromCart(Long cartItemId);
    void clearCart(User user);
    Optional<Cart> findByUserId(Long userId);
}
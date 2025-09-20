package com.example.project2.repository;

import com.example.project2.entity.Cart;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface CartRepository extends BaseRepository<Cart, Long> {
    Optional<Cart> findByUserId(Long userId);
}
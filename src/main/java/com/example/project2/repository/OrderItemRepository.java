package com.example.project2.repository;

import com.example.project2.entity.OrderItem;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface OrderItemRepository extends BaseRepository<OrderItem, Long> {
    List<OrderItem> findByOrderId(Long orderId);
}
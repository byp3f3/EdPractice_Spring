package com.example.project2.service;

import com.example.project2.entity.Order;
import com.example.project2.entity.User;

import java.util.List;

public interface OrderService extends BaseService<Order, Long> {
    Order createOrder(User user, String address, String phone);
    Order createOrderFromCart(User user);
    List<Order> getOrdersByUser(User user);
    List<Order> getAllOrders();
    Order updateOrderStatus(Long orderId, Order.OrderStatus status);
    Order updateOrderStatus(Long orderId, String status);
    long count();
    double getTotalRevenue();
}
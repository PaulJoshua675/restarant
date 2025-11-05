package com.example.restaurant.service;

import com.example.restaurant.model.Order;
import com.example.restaurant.model.MenuItem;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class OrderService {
    private final Map<Long, Order> orders = new ConcurrentHashMap<>();
    // carts: userId -> (menuItemId -> quantity)
    private final Map<Long, Map<Long, Integer>> carts = new ConcurrentHashMap<>();
    private Long nextId = 1L;

    public Order createOrder(Long userId, Long restaurantId, List<MenuItem> items) {
        Order order = new Order();
        order.setId(nextId++);
        order.setUserId(userId);
        order.setRestaurantId(restaurantId);
        order.setItems(items);
        order.setStatus("PENDING");
        orders.put(order.getId(), order);
        return order;
    }

    // Cart operations
    public void addToCart(Long userId, Long menuItemId, int quantity) {
        carts.computeIfAbsent(userId, k -> new ConcurrentHashMap<>());
        Map<Long, Integer> cart = carts.get(userId);
        cart.merge(menuItemId, quantity, Integer::sum);
        if (cart.get(menuItemId) <= 0) {
            cart.remove(menuItemId);
        }
    }

    public Map<Long, Integer> getCart(Long userId) {
        return carts.getOrDefault(userId, new ConcurrentHashMap<>());
    }

    public void clearCart(Long userId) {
        carts.remove(userId);
    }

    public List<Order> getUserOrders(Long userId) {
        List<Order> userOrders = new ArrayList<>();
        for (Order order : orders.values()) {
            if (order.getUserId().equals(userId)) {
                userOrders.add(order);
            }
        }
        return userOrders;
    }
}
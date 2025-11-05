package com.example.restaurant.controller;

import com.example.restaurant.service.RestaurantService;
import com.example.restaurant.service.OrderService;
import com.example.restaurant.model.Restaurant;
import com.example.restaurant.model.MenuItem;
import com.example.restaurant.model.Order;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Controller
public class UserController {
    
    @Autowired
    private RestaurantService restaurantService;

    @Autowired
    private OrderService orderService;

    @GetMapping("/")
    public String home(Model model) {
        return "redirect:/home";
    }

    @GetMapping("/home")
    public String showHome(Model model, Authentication authentication) {
        model.addAttribute("restaurants", restaurantService.getAllRestaurants());
        
        // Add user's orders if authenticated
        if (authentication != null && authentication.isAuthenticated()) {
            // For demo purposes, using user ID 1
            Long userId = 1L;
            model.addAttribute("userOrders", orderService.getUserOrders(userId));
        }
        
        return "home";
    }

    @GetMapping("/login")
    public String showLogin() {
        return "login";
    }

    // Debug endpoint to inspect restaurants and menus at runtime
    @GetMapping("/api/restaurants")
    @ResponseBody
    public List<Restaurant> apiRestaurants() {
        return restaurantService.getAllRestaurants();
    }

    @GetMapping("/user/menu/{id}")
    public String viewMenu(@PathVariable Long id, Model model) {
        Restaurant restaurant = restaurantService.getRestaurant(id);
        model.addAttribute("restaurant", restaurant);
        return "menu";
    }

    @PostMapping("/user/order/add")
    public String addToOrder(
            @RequestParam Long restaurantId, 
            @RequestParam Long menuItemId,
            @RequestParam(defaultValue = "1") Integer quantity,
            Authentication authentication, 
            Model model) {
        MenuItem item = restaurantService.getMenuItemById(menuItemId);
        if (item != null && quantity > 0 && quantity <= 100) {
            // In this simple demo we don't have user IDs; map all users to ID 1
            Long userId = 1L;
            orderService.addToCart(userId, menuItemId, quantity);
        }
        return "redirect:/user/cart";
    }

    @GetMapping("/user/cart")
    public String viewCart(Authentication authentication, Model model) {
        Long userId = 1L; // demo user
        Map<Long, Integer> cart = orderService.getCart(userId);
        List<CartLine> lines = new ArrayList<>();
        double total = 0.0;
        for (Map.Entry<Long, Integer> e : cart.entrySet()) {
            MenuItem item = restaurantService.getMenuItemById(e.getKey());
            if (item != null) {
                int qty = e.getValue();
                double line = item.getPrice() * qty;
                lines.add(new CartLine(item, qty, line));
                total += line;
            }
        }
        model.addAttribute("lines", lines);
        model.addAttribute("total", total);
        return "cart";
    }

    @PostMapping("/user/order/checkout")
    public String checkout(@RequestParam Long restaurantId, Authentication authentication, Model model) {
        Long userId = 1L;
        Map<Long, Integer> cart = orderService.getCart(userId);
        List<MenuItem> items = new ArrayList<>();
        for (Map.Entry<Long, Integer> e : cart.entrySet()) {
            MenuItem m = restaurantService.getMenuItemById(e.getKey());
            if (m != null) {
                for (int i = 0; i < e.getValue(); i++) items.add(m);
            }
        }
        if (!items.isEmpty()) {
            Order order = orderService.createOrder(userId, restaurantId, items);
            orderService.clearCart(userId);
            model.addAttribute("orderId", order.getId());
        }
        return "redirect:/home";
    }

    // small DTO for cart lines
    public static class CartLine {
        private MenuItem item;
        private int quantity;
        private double lineTotal;

        public CartLine(MenuItem item, int quantity, double lineTotal) {
            this.item = item;
            this.quantity = quantity;
            this.lineTotal = lineTotal;
        }

        public MenuItem getItem() { return item; }
        public int getQuantity() { return quantity; }
        public double getLineTotal() { return lineTotal; }
    }
}
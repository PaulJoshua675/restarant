package com.example.restaurant.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.example.restaurant.model.MenuItem;
import com.example.restaurant.service.RestaurantService;

@Controller
@RequestMapping("/admin")
public class AdminController {
    
    @Autowired
    private RestaurantService restaurantService;

    @GetMapping("/restaurants")
    public String showRestaurants(Model model) {
        model.addAttribute("restaurants", restaurantService.getAllRestaurants());
        return "admin/restaurants";
    }

    @GetMapping("/restaurant/{id}")
    public String editRestaurant(@PathVariable Long id, Model model) {
        model.addAttribute("restaurant", restaurantService.getRestaurant(id));
        return "admin/edit-restaurant";
    }

    @PostMapping("/menu-item/add/{restaurantId}")
    public String addMenuItem(@PathVariable Long restaurantId, @ModelAttribute MenuItem menuItem) {
        restaurantService.addMenuItem(restaurantId, menuItem.getName(), menuItem.getDescription(), menuItem.getPrice());
        return "redirect:/admin/restaurant/" + restaurantId;
    }

    @PostMapping("/menu-item/update/{restaurantId}")
    public String updateMenuItem(@PathVariable Long restaurantId, @ModelAttribute MenuItem menuItem) {
        restaurantService.updateMenuItem(restaurantId, menuItem);
        return "redirect:/admin/restaurant/" + restaurantId;
    }

    @PostMapping("/menu-item/delete/{restaurantId}/{menuItemId}")
    public String deleteMenuItem(@PathVariable Long restaurantId, @PathVariable Long menuItemId) {
        restaurantService.deleteMenuItem(restaurantId, menuItemId);
        return "redirect:/admin/restaurant/" + restaurantId;
    }
}
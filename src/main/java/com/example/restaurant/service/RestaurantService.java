package com.example.restaurant.service;

import com.example.restaurant.model.Restaurant;
import com.example.restaurant.model.MenuItem;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class RestaurantService {
    private final Map<Long, Restaurant> restaurants = new ConcurrentHashMap<>();
    private Long nextId = 1L;

    public RestaurantService() {
        // Initialize with sample data
        initializeSampleData();
    }

    private void initializeSampleData() {
        // Italian Restaurant
        Restaurant r1 = new Restaurant();
    r1.setId(nextId++);
    r1.setName("Italian Delight");
    r1.setDescription("Authentic Italian Cuisine");
    // put restaurant first so addMenuItem can find it
    restaurants.put(r1.getId(), r1);
    addMenuItem(r1.getId(), "Pizza Margherita", "Fresh tomatoes, mozzarella, basil, and olive oil", 12.99);
    addMenuItem(r1.getId(), "Pasta Carbonara", "Creamy pasta with pancetta, eggs, and parmesan", 14.99);
    addMenuItem(r1.getId(), "Lasagna", "Layered pasta with meat sauce and cheese", 15.99);
    addMenuItem(r1.getId(), "Tiramisu", "Classic coffee-flavored Italian dessert", 6.99);
    addMenuItem(r1.getId(), "Bruschetta", "Toasted bread with tomatoes and garlic", 7.99);

        // Japanese Restaurant
        Restaurant r2 = new Restaurant();
    r2.setId(nextId++);
    r2.setName("Sushi Master");
    r2.setDescription("Fresh Japanese Sushi");
    restaurants.put(r2.getId(), r2);
    addMenuItem(r2.getId(), "California Roll", "Crab, avocado, and cucumber", 8.99);
    addMenuItem(r2.getId(), "Dragon Roll", "Eel, avocado, and cucumber with special sauce", 12.99);
    addMenuItem(r2.getId(), "Tempura Udon", "Thick noodles with crispy tempura", 13.99);
    addMenuItem(r2.getId(), "Salmon Nigiri", "Fresh salmon over pressed rice", 9.99);
    addMenuItem(r2.getId(), "Miso Soup", "Traditional Japanese soup with tofu", 3.99);

        // Burger Restaurant
        Restaurant r3 = new Restaurant();
    r3.setId(nextId++);
    r3.setName("Burger Palace");
    r3.setDescription("Gourmet Burgers");
    restaurants.put(r3.getId(), r3);
    addMenuItem(r3.getId(), "Classic Burger", "100% Angus beef patty with fresh vegetables", 10.99);
    addMenuItem(r3.getId(), "Cheese Burger", "With melted cheddar and special sauce", 11.99);
    addMenuItem(r3.getId(), "Bacon Supreme", "Double patty with bacon and cheese", 14.99);
    addMenuItem(r3.getId(), "Mushroom Swiss", "With sautéed mushrooms and Swiss cheese", 12.99);
    addMenuItem(r3.getId(), "Veggie Burger", "House-made plant-based patty", 9.99);

        // Mexican Restaurant
        Restaurant r4 = new Restaurant();
    r4.setId(nextId++);
    r4.setName("Taco Fiesta");
    r4.setDescription("Authentic Mexican Tacos");
    restaurants.put(r4.getId(), r4);
    addMenuItem(r4.getId(), "Street Tacos", "Three authentic corn tortilla tacos", 9.99);
    addMenuItem(r4.getId(), "Burrito Grande", "Large burrito with rice, beans, and meat", 11.99);
    addMenuItem(r4.getId(), "Quesadilla Supreme", "Large cheese quesadilla with meat", 10.99);
    addMenuItem(r4.getId(), "Nachos Supreme", "Loaded nachos with all toppings", 8.99);
    addMenuItem(r4.getId(), "Guacamole & Chips", "Fresh made guacamole", 6.99);

        // Indian Restaurant
        Restaurant r5 = new Restaurant();
    r5.setId(nextId++);
    r5.setName("Indian Spice");
    r5.setDescription("Traditional Indian Cuisine");
    restaurants.put(r5.getId(), r5);
    addMenuItem(r5.getId(), "Butter Chicken", "Creamy tomato curry with tender chicken", 14.99);
    addMenuItem(r5.getId(), "Vegetable Biryani", "Fragrant basmati rice with vegetables", 12.99);
    addMenuItem(r5.getId(), "Paneer Tikka", "Grilled cottage cheese with spices", 11.99);
    addMenuItem(r5.getId(), "Dal Makhani", "Creamy black lentils", 10.99);
    addMenuItem(r5.getId(), "Naan Bread", "Fresh baked Indian bread", 2.99);
    }

    public List<Restaurant> getAllRestaurants() {
        return new ArrayList<>(restaurants.values());
    }

    public Restaurant getRestaurant(Long id) {
        return restaurants.get(id);
    }

    public MenuItem addMenuItem(Long restaurantId, String name, String description, double price) {
        Restaurant restaurant = restaurants.get(restaurantId);
        if (restaurant != null) {
            MenuItem item = new MenuItem();
            item.setId(nextId++);
            item.setName(name);
            item.setDescription(description);
            item.setPrice(price);
            item.setRestaurantId(restaurantId);
            restaurant.getMenu().add(item);
            return item;
        }
        return null;
    }

    // Find a menu item by its id across all restaurants
    public MenuItem getMenuItemById(Long menuItemId) {
        if (menuItemId == null) return null;
        for (Restaurant r : restaurants.values()) {
            for (MenuItem m : r.getMenu()) {
                if (menuItemId.equals(m.getId())) {
                    return m;
                }
            }
        }
        return null;
    }

    public void updateMenuItem(Long restaurantId, MenuItem updatedItem) {
        Restaurant restaurant = restaurants.get(restaurantId);
        if (restaurant != null) {
            List<MenuItem> menu = restaurant.getMenu();
            for (int i = 0; i < menu.size(); i++) {
                MenuItem existing = menu.get(i);
                if (existing.getId().equals(updatedItem.getId())) {
                    // Preserve IDs and restaurantId, update mutable fields
                    existing.setName(updatedItem.getName());
                    existing.setDescription(updatedItem.getDescription());
                    existing.setPrice(updatedItem.getPrice());
                    // ensure restaurantId remains correct
                    existing.setRestaurantId(restaurantId);
                    break;
                }
            }
        }
    }

    public void deleteMenuItem(Long restaurantId, Long menuItemId) {
        Restaurant restaurant = restaurants.get(restaurantId);
        if (restaurant != null) {
            restaurant.getMenu().removeIf(item -> item.getId().equals(menuItemId));
        }
    }
}
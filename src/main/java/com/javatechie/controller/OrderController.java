package com.javatechie.controller;

import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/v1")
public class OrderController {

    @GetMapping("/products/categories")
    public Map<String, List<Map<String, Object>>> getProductCategories() {
        Map<String, List<Map<String, Object>>> categories = new HashMap<>();

        // This would come from products in WebSocketController
        List<Map<String, Object>> burgers = new ArrayList<>();
        burgers.add(createProductMap("1", "Beef Burger", 320, "Burger"));
        burgers.add(createProductMap("2", "Chicken Burger", 280, "Burger"));

        List<Map<String, Object>> pizzas = new ArrayList<>();
        pizzas.add(createProductMap("3", "Chicken Pizza", 550, "Pizza"));
        pizzas.add(createProductMap("4", "Veg Pizza", 450, "Pizza"));

        categories.put("burgers", burgers);
        categories.put("pizzas", pizzas);

        return categories;
    }

    private Map<String, Object> createProductMap(String id, String name, double price, String category) {
        Map<String, Object> product = new HashMap<>();
        product.put("id", id);
        product.put("name", name);
        product.put("price", price);
        product.put("category", category);
        product.put("image", "https://via.placeholder.com/300x200?text=" + name.replace(" ", "+"));
        return product;
    }

    @GetMapping("/dashboard/stats")
    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("dailyOrders", 156);
        stats.put("weeklyRevenue", 125000);
        stats.put("activeCustomers", 89);
        stats.put("pendingDeliveries", 23);
        stats.put("topProduct", "Beef Burger");
        stats.put("topRider", "Mohammad Ali");
        return stats;
    }

    @PostMapping("/notification")
    public Map<String, Object> sendNotification(@RequestBody Map<String, Object> notification) {
        System.out.println("📢 Notification: " + notification);
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Notification sent");
        response.put("timestamp", new Date().toString());
        return response;
    }
}
package com.javatechie.controller;

import com.javatechie.model.*;
import com.javatechie.repository.*;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseBody;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Controller
public class WebSocketController {

    private final SimpMessagingTemplate messagingTemplate;
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final RiderRepository riderRepository;
    private final UserRepository userRepository;
    private final ChatMessageRepository chatMessageRepository;

    public WebSocketController(SimpMessagingTemplate messagingTemplate,
                               OrderRepository orderRepository,
                               ProductRepository productRepository,
                               RiderRepository riderRepository,
                               UserRepository userRepository,
                               ChatMessageRepository chatMessageRepository) {
        this.messagingTemplate = messagingTemplate;
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.riderRepository = riderRepository;
        this.userRepository = userRepository;
        this.chatMessageRepository = chatMessageRepository;
        
        initializeSampleData();
    }

    private void initializeSampleData() {
        if (productRepository.count() == 0) {
            List<Product> products = new ArrayList<>();
            products.add(createProduct("1", "Beef Burger", 320, "Burger", "https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=400&h=300&fit=crop", 100, "active", "Juicy beef patty with cheese"));
            products.add(createProduct("2", "Chicken Pizza", 550, "Pizza", "https://images.unsplash.com/photo-1565299624946-b28f40a0ae38?w=400&h=300&fit=crop", 50, "active", "Spicy chicken with mozzarella"));
            products.add(createProduct("3", "Chicken Biryani", 280, "Rice", "https://images.unsplash.com/photo-1631452180519-c014fe946bc7?w=400&h=300&fit=crop", 80, "active", "Traditional Bengali style biryani"));
            products.add(createProduct("4", "Fried Chicken", 280, "Chicken", "https://images.unsplash.com/photo-1626082895612-9e6d8e8c2b1c?w=400&h=300&fit=crop", 60, "active", "Crispy fried chicken wings"));
            productRepository.saveAll(products);
        }

        if (riderRepository.count() == 0) {
            List<Rider> riders = new ArrayList<>();
            riders.add(createRider("rider_001", "Mohammad Ali", "+8801712345678", "Motorcycle", 4.5, "available", 0, null));
            riders.add(createRider("rider_002", "Abdul Karim", "+8801712345679", "Bike", 4.2, "busy", 12, "ORD001"));
            riders.add(createRider("rider_003", "Rahim Khan", "+8801712345680", "Motorcycle", 4.8, "available", 45, null));
            riderRepository.saveAll(riders);
        }
    }

    private Product createProduct(String id, String name, double price, String category, String image, int stock, String status, String desc) {
        Product p = new Product();
        p.setId(id);
        p.setName(name);
        p.setPrice(price);
        p.setCategory(category);
        p.setImage(image);
        p.setStock(stock);
        p.setStatus(status);
        p.setDescription(desc);
        return p;
    }

    private Rider createRider(String id, String name, String phone, String vehicle, double rating, String status, int deliveryCount, String currentOrderId) {
        Rider r = new Rider();
        r.setId(id);
        r.setName(name);
        r.setPhone(phone);
        r.setVehicle(vehicle);
        r.setRating(rating);
        r.setStatus(status);
        r.setDeliveryCount(deliveryCount);
        r.setCurrentOrderId(currentOrderId);
        r.setLastActive(LocalDateTime.now());
        return r;
    }

    // ========== RIDER APPROVAL & REGISTRATION ==========
    @MessageMapping("/rider/register")
    @SendTo("/topic/admin/riders")
    public Rider handleRiderRegistration(Rider rider) {
        System.out.println("📝 New Rider Registration: " + rider.getName());
        rider.setApprovalStatus("pending");
        rider.setStatus("offline");
        return riderRepository.save(rider);
    }

    @MessageMapping("/admin/rider/approve")
    public void handleRiderApproval(Map<String, String> request) {
        String riderId = request.get("riderId");
        String status = request.get("status"); // approved or rejected
        String reason = request.get("reason");

        riderRepository.findById(riderId).ifPresent(rider -> {
            rider.setApprovalStatus(status);
            rider.setRejectReason(reason);
            riderRepository.save(rider);
            messagingTemplate.convertAndSend("/topic/rider/" + riderId + "/approval", rider);
            messagingTemplate.convertAndSend("/topic/admin/riders", rider);
        });
    }

    // ========== ORDER RATING ==========
    @MessageMapping("/order/rate")
    public void handleOrderRating(Map<String, Object> request) {
        String orderId = (String) request.get("orderId");
        int foodRating = (int) request.get("foodRating");
        int riderRating = (int) request.get("riderRating");

        orderRepository.findById(orderId).ifPresent(order -> {
            order.setFoodRating(foodRating);
            order.setRiderRating(riderRating);
            orderRepository.save(order);

            // Update rider rating
            if (order.getRiderId() != null) {
                riderRepository.findById(order.getRiderId()).ifPresent(rider -> {
                    // Simple average formula for demo
                    double newRating = (rider.getRating() * rider.getDeliveryCount() + riderRating) / (rider.getDeliveryCount() + 1);
                    rider.setRating(Math.round(newRating * 10.0) / 10.0);
                    riderRepository.save(rider);
                    messagingTemplate.convertAndSend("/topic/rider/update", rider);
                });
            }
            messagingTemplate.convertAndSend("/topic/order", order);
        });
    }

    // ========== ORDER MANAGEMENT ==========

    @MessageMapping("/order/status")
    @SendTo("/topic/order")
    public Order handleOrderStatus(Order order) {
        System.out.println("📦 Received order update: " + order.getOrderId() + " | Status: " + order.getStatus() + " | Rider: " + order.getRiderName());

        if (order.getOrderId() == null || order.getOrderId().isEmpty()) {
            order.setOrderId("ORD" + System.currentTimeMillis() + (int)(Math.random() * 1000));
        }

        // Merge with existing order in DB if present to prevent wiping out userId, items, address etc.
        Optional<Order> existingOpt = orderRepository.findById(order.getOrderId());
        if (existingOpt.isPresent()) {
            Order existing = existingOpt.get();
            if (order.getStatus() != null && !order.getStatus().isEmpty()) {
                existing.setStatus(order.getStatus());
            }
            if (order.getRiderId() != null && !order.getRiderId().isEmpty()) {
                existing.setRiderId(order.getRiderId());
            }
            if (order.getRiderName() != null && !order.getRiderName().isEmpty()) {
                existing.setRiderName(order.getRiderName());
            }
            if (order.getRiderPhone() != null && !order.getRiderPhone().isEmpty()) {
                existing.setRiderPhone(order.getRiderPhone());
            }
            if (order.getTime() != null && !order.getTime().isEmpty()) {
                existing.setTime(order.getTime());
            }
            if (order.getDeliveredTime() != null && !order.getDeliveredTime().isEmpty()) {
                existing.setDeliveredTime(order.getDeliveredTime());
            }
            if (order.getFromSource() != null) {
                existing.setFromSource(order.getFromSource());
            }
            order = existing;
        }

        if (order.getTime() == null || order.getTime().isEmpty()) {
            order.setTime(LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
        }

        if (order.getDate() == null) {
            order.setDate(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        }

        // Save order to DB
        Order savedOrder = orderRepository.save(order);

        // Track user
        if (order.getUserId() != null) {
            User user = userRepository.findById(order.getUserId()).orElse(new User(order.getUserId(), order.getUserName(), null, order.getPhone(), order.getAddress(), LocalDateTime.now(), 0, 0));
            user.setLastActive(LocalDateTime.now());
            user.setOrderCount(user.getOrderCount() + 1);
            userRepository.save(user);
        }

        // If order is ready or confirmed, notify available riders
        if ("Ready".equals(order.getStatus()) || "Confirmed".equals(order.getStatus())) {
            notifyAvailableRiders(order);
        }

        // If rider assigned, notify rider
        if (order.getRiderId() != null && ("On the way".equals(order.getStatus()) || "Assigned".equals(order.getStatus()))) {
            notifyRider(order);
        }

        // If order delivered, update rider stats
        if ("Delivered".equals(order.getStatus()) && order.getRiderId() != null) {
            riderRepository.findById(order.getRiderId()).ifPresent(rider -> {
                rider.setDeliveryCount(rider.getDeliveryCount() + 1);
                rider.setCurrentOrderId(null);
                rider.setStatus("available");
                riderRepository.save(rider);
                messagingTemplate.convertAndSend("/topic/rider/update", rider);
            });
        }

        return savedOrder;
    }

    @MessageMapping("/admin/order/update")
    @SendTo("/topic/order")
    public Order handleAdminOrderUpdate(Order order) {
        System.out.println("🛠️ Admin updating order: " + order.getOrderId() + " | Status: " + order.getStatus());

        Optional<Order> existingOpt = orderRepository.findById(order.getOrderId());
        if (existingOpt.isPresent()) {
            Order existing = existingOpt.get();
            if (order.getStatus() != null && !order.getStatus().isEmpty()) {
                existing.setStatus(order.getStatus());
            }
            if (order.getRiderId() != null && !order.getRiderId().isEmpty()) {
                existing.setRiderId(order.getRiderId());
            }
            if (order.getRiderName() != null && !order.getRiderName().isEmpty()) {
                existing.setRiderName(order.getRiderName());
            }
            if (order.getRiderPhone() != null && !order.getRiderPhone().isEmpty()) {
                existing.setRiderPhone(order.getRiderPhone());
            }
            if (order.getTime() != null && !order.getTime().isEmpty()) {
                existing.setTime(order.getTime());
            }
            if (order.getDeliveredTime() != null && !order.getDeliveredTime().isEmpty()) {
                existing.setDeliveredTime(order.getDeliveredTime());
            }
            order = existing;
        }

        Order savedOrder = orderRepository.save(order);

        if (savedOrder.getRiderId() != null) {
            final String assignedOrderId = savedOrder.getOrderId();
            riderRepository.findById(savedOrder.getRiderId()).ifPresent(rider -> {
                rider.setCurrentOrderId(assignedOrderId);
                rider.setStatus("busy");
                riderRepository.save(rider);
                messagingTemplate.convertAndSend("/topic/rider/update", rider);
            });
        }

        return savedOrder;
    }

    // ========== RIDER MANAGEMENT ==========

    @MessageMapping("/rider/status")
    public void handleRiderStatus(Map<String, Object> statusData) {
        String riderId = (String) statusData.get("riderId");
        String status = (String) statusData.get("status");

        riderRepository.findById(riderId).ifPresent(rider -> {
            rider.setStatus(status);
            rider.setLastActive(LocalDateTime.now());
            riderRepository.save(rider);

            Map<String, Object> update = new HashMap<>();
            update.put("riderId", riderId);
            update.put("status", status);
            update.put("name", rider.getName());
            update.put("deliveryCount", rider.getDeliveryCount());

            messagingTemplate.convertAndSend("/topic/rider/status", update);
        });
    }

    @MessageMapping("/rider/location")
    @SendTo("/topic/rider/location")
    public Map<String, Object> handleRiderLocation(Map<String, Object> locationData) {
        return locationData;
    }

    // ========== CHAT MANAGEMENT ==========

    @MessageMapping("/chat/send")
    @SendTo("/topic/chat")
    public ChatMessage handleChatMessage(ChatMessage chat) {
        if (chat.getTime() == null) {
            chat.setTime(LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
        }
        if (chat.getTimestamp() == null) {
            chat.setTimestamp(String.valueOf(System.currentTimeMillis()));
        }
        return chatMessageRepository.save(chat);
    }

    @MessageMapping("/chat")
    @SendTo("/topic/chat")
    public ChatMessage handleChat(ChatMessage chat) {
        return handleChatMessage(chat);
    }

    @MessageMapping("/rider/request")
    @SendTo("/topic/rider/request")
    public Map<String, Object> handleRiderRequest(Map<String, Object> request) {
        System.out.println("🏍️ Rider request update: " + request);
        return request;
    }

    // ========== PRODUCT MANAGEMENT ==========

    @MessageMapping("/product/update")
    @SendTo("/topic/products")
    public Product handleProductUpdate(Product product) {
        System.out.println("🛒 Product update: " + product.getName());
        return productRepository.save(product);
    }

    // ========== REST ENDPOINTS ==========

    @GetMapping("/")
    public String index() {
        return "redirect:/index.html";
    }

    @GetMapping("/api/products")
    @ResponseBody
    public List<Product> getProducts() {
        return productRepository.findAll();
    }

    @GetMapping("/api/products/active")
    @ResponseBody
    public List<Product> getActiveProducts() {
        return productRepository.findByStatus("active");
    }

    @GetMapping("/api/orders")
    @ResponseBody
    public List<Order> getOrders() {
        return orderRepository.findAll();
    }

    @GetMapping("/api/orders/pending")
    @ResponseBody
    public List<Order> getPendingOrders() {
        return orderRepository.findByStatusNot("Delivered");
    }

    @GetMapping("/api/orders/user/{userId}")
    @ResponseBody
    public List<Order> getUserOrders(@PathVariable String userId) {
        return orderRepository.findByUserId(userId);
    }

    @GetMapping("/api/riders")
    @ResponseBody
    public List<Rider> getRiders() {
        return riderRepository.findAll();
    }

    @GetMapping("/api/riders/available")
    @ResponseBody
    public List<Rider> getAvailableRiders() {
        return riderRepository.findByStatus("available");
    }

    @GetMapping("/api/stats")
    @ResponseBody
    public Map<String, Object> getStats() {
        Map<String, Object> stats = new HashMap<>();
        List<Order> allOrders = orderRepository.findAll();
        
        long pendingCount = allOrders.stream().filter(o -> !"Delivered".equals(o.getStatus()) && !"Cancelled".equals(o.getStatus())).count();
        long deliveredCount = allOrders.stream().filter(o -> "Delivered".equals(o.getStatus())).count();
        double totalRevenue = allOrders.stream().filter(o -> "Delivered".equals(o.getStatus())).mapToDouble(Order::getTotalAmount).sum();

        stats.put("totalOrders", allOrders.size());
        stats.put("pendingOrders", pendingCount);
        stats.put("deliveredOrders", deliveredCount);
        stats.put("totalRevenue", totalRevenue);
        stats.put("activeUsers", userRepository.count());
        stats.put("activeRiders", riderRepository.findByStatus("available").size());
        stats.put("totalProducts", productRepository.count());
        stats.put("timestamp", LocalDateTime.now().toString());

        return stats;
    }

    @GetMapping("/api/health")
    @ResponseBody
    public Map<String, Object> healthCheck() {
        Map<String, Object> health = new HashMap<>();
        health.put("status", "UP");
        health.put("timestamp", LocalDateTime.now().toString());
        health.put("orders", orderRepository.count());
        health.put("users", userRepository.count());
        health.put("riders", riderRepository.count());
        health.put("products", productRepository.count());
        return health;
    }

    // ========== HELPER METHODS ==========

    private void notifyAvailableRiders(Order order) {
        List<Rider> availableRiders = riderRepository.findByStatus("available");
        if (!availableRiders.isEmpty()) {
            Map<String, Object> notification = new HashMap<>();
            notification.put("type", "NEW_ORDER");
            notification.put("orderId", order.getOrderId());
            notification.put("customerName", order.getUserName());
            notification.put("address", order.getAddress());
            notification.put("totalAmount", order.getTotalAmount());
            notification.put("items", order.getItems());
            notification.put("timestamp", LocalDateTime.now().toString());

            messagingTemplate.convertAndSend("/topic/rider/notifications", notification);
        }
    }

    private void notifyRider(Order order) {
        if (order.getRiderId() != null) {
            Map<String, Object> notification = new HashMap<>();
            notification.put("type", "ORDER_ASSIGNED");
            notification.put("orderId", order.getOrderId());
            notification.put("customerName", order.getUserName());
            notification.put("customerPhone", order.getPhone());
            notification.put("address", order.getAddress());
            notification.put("items", order.getItems());
            notification.put("timestamp", LocalDateTime.now().toString());

            messagingTemplate.convertAndSend("/topic/rider/" + order.getRiderId(), notification);
        }
    }
}
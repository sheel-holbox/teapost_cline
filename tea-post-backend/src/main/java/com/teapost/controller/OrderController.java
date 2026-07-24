package com.teapost.controller;

import com.teapost.model.Order;
import com.teapost.model.Order.OrderStatus;
import com.teapost.model.User;
import com.teapost.service.OrderService;
import com.teapost.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*")
public class OrderController {

    private final OrderService orderService;
    private final UserService userService;

    public OrderController(OrderService orderService, UserService userService) {
        this.orderService = orderService;
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<?> createOrder(@RequestBody OrderRequest request) {
        try {
            User user = userService.findById(request.userId)
                    .orElseThrow(() -> new IllegalArgumentException("User not found"));

            List<OrderService.OrderRequestItem> items = request.items.stream()
                    .map(i -> new OrderService.OrderRequestItem(i.productId, i.quantity))
                    .toList();

            Order order = orderService.createOrder(user, items);
            return ResponseEntity.status(HttpStatus.CREATED).body(order);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Order>> getOrdersByUser(@PathVariable Long userId) {
        return userService.findById(userId)
                .map(user -> ResponseEntity.ok(orderService.getOrdersByUser(user)))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<Order>> getOrdersByStatus(@PathVariable OrderStatus status) {
        return ResponseEntity.ok(orderService.getOrdersByStatus(status));
    }

    @PatchMapping("/{orderId}/status")
    public ResponseEntity<?> updateOrderStatus(@PathVariable Long orderId,
                                                @RequestBody StatusUpdate statusUpdate) {
        try {
            Order updated = orderService.updateOrderStatus(orderId, statusUpdate.status);
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // ---------- DTOs ----------

    public static class OrderRequest {
        public Long userId;
        public List<ItemRequest> items;
    }

    public static class ItemRequest {
        public Long productId;
        public Integer quantity;
    }

    public static class StatusUpdate {
        public OrderStatus status;
    }
}

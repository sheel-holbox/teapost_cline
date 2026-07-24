package com.teapost.service;

import com.teapost.model.Order;
import com.teapost.model.Order.OrderItem;
import com.teapost.model.Order.OrderStatus;
import com.teapost.model.Product;
import com.teapost.model.User;
import com.teapost.repository.OrderRepository;
import com.teapost.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    public OrderService(OrderRepository orderRepository,
                        ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
    }

    @Transactional
    public Order createOrder(User user, List<OrderRequestItem> items) {
        Order order = new Order(user);
        BigDecimal total = BigDecimal.ZERO;

        for (OrderRequestItem req : items) {
            Product product = productRepository.findById(req.productId)
                    .orElseThrow(() -> new IllegalArgumentException("Product not found: " + req.productId));

            if (product.getStockQuantity() < req.quantity) {
                throw new IllegalArgumentException("Insufficient stock for product: " + product.getName());
            }

            OrderItem item = new OrderItem(product, req.quantity);
            item.setOrder(order);
            order.getItems().add(item);

            total = total.add(product.getPrice().multiply(BigDecimal.valueOf(req.quantity)));

            // Reduce stock
            product.setStockQuantity(product.getStockQuantity() - req.quantity);
            productRepository.save(product);
        }

        order.setTotalAmount(total);
        return orderRepository.save(order);
    }

    public List<Order> getOrdersByUser(User user) {
        return orderRepository.findByUserOrderByCreatedAtDesc(user);
    }

    public List<Order> getOrdersByStatus(OrderStatus status) {
        return orderRepository.findByStatusOrderByCreatedAtDesc(status);
    }

    @Transactional
    public Order updateOrderStatus(Long orderId, OrderStatus newStatus) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderId));
        order.setStatus(newStatus);
        return orderRepository.save(order);
    }

    // ---------- DTO ----------

    public static class OrderRequestItem {
        public Long productId;
        public Integer quantity;

        public OrderRequestItem() {}

        public OrderRequestItem(Long productId, Integer quantity) {
            this.productId = productId;
            this.quantity = quantity;
        }
    }
}

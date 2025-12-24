package com.lawyus.elk.controller;

import com.lawyus.elk.entity.Order;
import com.lawyus.elk.service.OrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private static final Logger logger = LoggerFactory.getLogger(OrderController.class);

    @Autowired
    private OrderService orderService;

    @PostMapping
    public ResponseEntity<Order> createOrder(@RequestBody Order order) {
        logger.info("Creating order for user ID: {}", order.getUserId());
        try {
            Order createdOrder = orderService.createOrder(order);
            logger.info("Successfully created order with ID: {}", createdOrder.getId());
            return ResponseEntity.ok(createdOrder);
        } catch (Exception e) {
            logger.error("Error creating order for user ID: {}", order.getUserId(), e);
            return ResponseEntity.status(500).build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrderById(@PathVariable Long id) {
        logger.info("Fetching order with ID: {}", id);
        try {
            Order order = orderService.getOrderById(id);
            if (order != null) {
                logger.info("Successfully fetched order with ID: {}", id);
                return ResponseEntity.ok(order);
            } else {
                logger.warn("Order not found with ID: {}", id);
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            logger.error("Error fetching order with ID: {}", id, e);
            return ResponseEntity.status(500).build();
        }
    }

    @GetMapping
    public ResponseEntity<List<Order>> getAllOrders() {
        logger.info("Fetching all orders");
        try {
            List<Order> orders = orderService.getAllOrders();
            logger.info("Successfully fetched {} orders", orders.size());
            return ResponseEntity.ok(orders);
        } catch (Exception e) {
            logger.error("Error fetching all orders", e);
            return ResponseEntity.status(500).build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Order> updateOrder(@PathVariable Long id, @RequestBody Order orderDetails) {
        logger.info("Updating order with ID: {}", id);
        try {
            Order updatedOrder = orderService.updateOrder(id, orderDetails);
            logger.info("Successfully updated order with ID: {}", id);
            return ResponseEntity.ok(updatedOrder);
        } catch (Exception e) {
            logger.error("Error updating order with ID: {}", id, e);
            return ResponseEntity.status(500).build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrder(@PathVariable Long id) {
        logger.info("Deleting order with ID: {}", id);
        try {
            orderService.deleteOrder(id);
            logger.info("Successfully deleted order with ID: {}", id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            logger.error("Error deleting order with ID: {}", id, e);
            return ResponseEntity.status(500).build();
        }
    }
}
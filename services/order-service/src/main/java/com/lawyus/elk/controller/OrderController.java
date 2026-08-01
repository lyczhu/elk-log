package com.lawyus.elk.controller;

import com.lawyus.elk.entity.Order;
import com.lawyus.elk.service.OrderService;
import jakarta.validation.Valid;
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
    public ResponseEntity<Order> createOrder(@Valid @RequestBody Order order) {
        logger.info("Creating order for user ID: {}", order.getUserId());
        Order createdOrder = orderService.createOrder(order);
        logger.info("Successfully created order with ID: {}", createdOrder.getId());
        return ResponseEntity.ok(createdOrder);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrderById(@PathVariable Long id) {
        logger.info("Fetching order with ID: {}", id);
        Order order = orderService.getOrderById(id);
        logger.info("Successfully fetched order with ID: {}", id);
        return ResponseEntity.ok(order);
    }

    @GetMapping
    public ResponseEntity<List<Order>> getAllOrders() {
        logger.info("Fetching all orders");
        List<Order> orders = orderService.getAllOrders();
        logger.info("Successfully fetched {} orders", orders.size());
        return ResponseEntity.ok(orders);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Order> updateOrder(@PathVariable Long id, @Valid @RequestBody Order orderDetails) {
        logger.info("Updating order with ID: {}", id);
        Order updatedOrder = orderService.updateOrder(id, orderDetails);
        logger.info("Successfully updated order with ID: {}", id);
        return ResponseEntity.ok(updatedOrder);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrder(@PathVariable Long id) {
        logger.info("Deleting order with ID: {}", id);
        orderService.deleteOrder(id);
        logger.info("Successfully deleted order with ID: {}", id);
        return ResponseEntity.ok().build();
    }
}

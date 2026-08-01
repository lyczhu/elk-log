package com.lawyus.elk.service;

import com.lawyus.elk.entity.Order;
import com.lawyus.elk.common.exception.ResourceNotFoundException;
import com.lawyus.elk.repository.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrderService {

    private static final Logger logger = LoggerFactory.getLogger(OrderService.class);

    @Autowired
    private OrderRepository orderRepository;

    public Order createOrder(Order order) {
        logger.debug("Saving order to database for user ID: {}", order.getUserId());
        return orderRepository.save(order);
    }

    public Order getOrderById(Long id) {
        logger.debug("Retrieving order by ID: {}", id);
        return orderRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Order not found with ID: {}", id);
                    return new ResourceNotFoundException("Order not found with ID: " + id);
                });
    }

    public List<Order> getAllOrders() {
        logger.debug("Retrieving all orders from database");
        return orderRepository.findAll();
    }

    public Order updateOrder(Long id, Order orderDetails) {
        logger.debug("Updating order with ID: {}", id);
        Order order = getOrderById(id);
        order.setUserId(orderDetails.getUserId());
        order.setProductName(orderDetails.getProductName());
        order.setQuantity(orderDetails.getQuantity());
        order.setPrice(orderDetails.getPrice());
        order.setTotalAmount(orderDetails.getTotalAmount());
        return orderRepository.save(order);
    }

    public void deleteOrder(Long id) {
        logger.debug("Deleting order with ID: {}", id);
        if (!orderRepository.existsById(id)) {
            logger.warn("Order not found with ID: {}", id);
            throw new ResourceNotFoundException("Order not found with ID: " + id);
        }
        orderRepository.deleteById(id);
    }
}
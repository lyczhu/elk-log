package com.lawyus.elk.controller;

import com.lawyus.elk.entity.Payment;
import com.lawyus.elk.service.PaymentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private static final Logger logger = LoggerFactory.getLogger(PaymentController.class);

    @Autowired
    private PaymentService paymentService;

    @PostMapping
    public ResponseEntity<Payment> processPayment(@RequestBody Payment payment) {
        logger.info("Processing payment for order ID: {}", payment.getOrderId());
        try {
            Payment processedPayment = paymentService.processPayment(payment);
            logger.info("Successfully processed payment with ID: {}", processedPayment.getId());
            return ResponseEntity.ok(processedPayment);
        } catch (Exception e) {
            logger.error("Error processing payment for order ID: {}", payment.getOrderId(), e);
            return ResponseEntity.status(500).build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Payment> getPaymentById(@PathVariable Long id) {
        logger.info("Fetching payment with ID: {}", id);
        try {
            Payment payment = paymentService.getPaymentById(id);
            if (payment != null) {
                logger.info("Successfully fetched payment with ID: {}", id);
                return ResponseEntity.ok(payment);
            } else {
                logger.warn("Payment not found with ID: {}", id);
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            logger.error("Error fetching payment with ID: {}", id, e);
            return ResponseEntity.status(500).build();
        }
    }

    @GetMapping
    public ResponseEntity<List<Payment>> getAllPayments() {
        logger.info("Fetching all payments");
        try {
            List<Payment> payments = paymentService.getAllPayments();
            logger.info("Successfully fetched {} payments", payments.size());
            return ResponseEntity.ok(payments);
        } catch (Exception e) {
            logger.error("Error fetching all payments", e);
            return ResponseEntity.status(500).build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Payment> updatePayment(@PathVariable Long id, @RequestBody Payment paymentDetails) {
        logger.info("Updating payment with ID: {}", id);
        try {
            Payment updatedPayment = paymentService.updatePayment(id, paymentDetails);
            logger.info("Successfully updated payment with ID: {}", id);
            return ResponseEntity.ok(updatedPayment);
        } catch (Exception e) {
            logger.error("Error updating payment with ID: {}", id, e);
            return ResponseEntity.status(500).build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePayment(@PathVariable Long id) {
        logger.info("Deleting payment with ID: {}", id);
        try {
            paymentService.deletePayment(id);
            logger.info("Successfully deleted payment with ID: {}", id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            logger.error("Error deleting payment with ID: {}", id, e);
            return ResponseEntity.status(500).build();
        }
    }
}
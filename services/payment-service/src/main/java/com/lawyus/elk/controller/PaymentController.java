package com.lawyus.elk.controller;

import com.lawyus.elk.entity.Payment;
import com.lawyus.elk.service.PaymentService;
import jakarta.validation.Valid;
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
    public ResponseEntity<Payment> processPayment(@Valid @RequestBody Payment payment) {
        logger.info("Processing payment for order ID: {}", payment.getOrderId());
        Payment processedPayment = paymentService.processPayment(payment);
        logger.info("Successfully processed payment with ID: {}", processedPayment.getId());
        return ResponseEntity.ok(processedPayment);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Payment> getPaymentById(@PathVariable Long id) {
        logger.info("Fetching payment with ID: {}", id);
        Payment payment = paymentService.getPaymentById(id);
        logger.info("Successfully fetched payment with ID: {}", id);
        return ResponseEntity.ok(payment);
    }

    @GetMapping
    public ResponseEntity<List<Payment>> getAllPayments() {
        logger.info("Fetching all payments");
        List<Payment> payments = paymentService.getAllPayments();
        logger.info("Successfully fetched {} payments", payments.size());
        return ResponseEntity.ok(payments);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Payment> updatePayment(@PathVariable Long id, @Valid @RequestBody Payment paymentDetails) {
        logger.info("Updating payment with ID: {}", id);
        Payment updatedPayment = paymentService.updatePayment(id, paymentDetails);
        logger.info("Successfully updated payment with ID: {}", id);
        return ResponseEntity.ok(updatedPayment);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePayment(@PathVariable Long id) {
        logger.info("Deleting payment with ID: {}", id);
        paymentService.deletePayment(id);
        logger.info("Successfully deleted payment with ID: {}", id);
        return ResponseEntity.ok().build();
    }
}

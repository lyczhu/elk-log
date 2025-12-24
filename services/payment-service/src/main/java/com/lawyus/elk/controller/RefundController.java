package com.lawyus.elk.controller;

import com.lawyus.elk.service.RefundService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/payments/refunds")
public class RefundController {

    private static final Logger logger = LoggerFactory.getLogger(RefundController.class);

    @Autowired
    private RefundService refundService;

    @PostMapping("/{paymentId}")
    public ResponseEntity<String> processRefund(
            @PathVariable Long paymentId,
            @RequestParam BigDecimal amount) {
        
        logger.info("Received refund request for payment ID: {}, amount: {}", paymentId, amount);
        
        try {
            boolean success = refundService.processRefund(paymentId, amount);
            
            if (success) {
                logger.info("Refund request accepted for payment ID: {}", paymentId);
                return ResponseEntity.accepted().body("Refund processing started");
            } else {
                logger.warn("Refund request rejected for payment ID: {}", paymentId);
                return ResponseEntity.badRequest().body("Refund request rejected");
            }
        } catch (Exception e) {
            logger.error("Error processing refund request for payment ID: {}", paymentId, e);
            return ResponseEntity.status(500).body("Internal server error");
        }
    }

    @GetMapping("/{paymentId}/status")
    public ResponseEntity<String> getRefundStatus(@PathVariable Long paymentId) {
        logger.info("Received refund status request for payment ID: {}", paymentId);
        
        try {
            String status = refundService.getRefundStatus(paymentId);
            logger.info("Returning refund status for payment ID {}: {}", paymentId, status);
            return ResponseEntity.ok(status);
        } catch (Exception e) {
            logger.error("Error retrieving refund status for payment ID: {}", paymentId, e);
            return ResponseEntity.status(500).body("Internal server error");
        }
    }
}
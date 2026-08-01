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

        boolean success = refundService.processRefund(paymentId, amount);

        if (success) {
            logger.info("Refund request accepted for payment ID: {}", paymentId);
            return ResponseEntity.accepted().body("Refund processing started");
        } else {
            logger.warn("Refund request rejected for payment ID: {}", paymentId);
            return ResponseEntity.badRequest().body("Refund request rejected");
        }
    }

    @GetMapping("/{paymentId}/status")
    public ResponseEntity<String> getRefundStatus(@PathVariable Long paymentId) {
        logger.info("Received refund status request for payment ID: {}", paymentId);

        String status = refundService.getRefundStatus(paymentId);
        logger.info("Returning refund status for payment ID {}: {}", paymentId, status);
        return ResponseEntity.ok(status);
    }
}

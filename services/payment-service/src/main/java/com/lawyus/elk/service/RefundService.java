package com.lawyus.elk.service;

import com.lawyus.elk.entity.Payment;
import com.lawyus.elk.repository.PaymentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Optional;

@Service
public class RefundService {

    private static final Logger logger = LoggerFactory.getLogger(RefundService.class);

    @Autowired
    private PaymentRepository paymentRepository;

    /**
     * 处理退款 - 模拟金融交易
     */
    public boolean processRefund(Long paymentId, BigDecimal refundAmount) {
        String transactionId = "refund-" + System.currentTimeMillis();
        MDC.put("transaction_id", transactionId);
        
        logger.info("Starting refund process for payment ID: {}, refund amount: {}", paymentId, refundAmount);
        
        try {
            long startTime = System.currentTimeMillis();
            
            // 查找原始支付记录
            logger.debug("Retrieving original payment record for ID: {}", paymentId);
            Optional<Payment> optionalPayment = paymentRepository.findById(paymentId);
            
            if (!optionalPayment.isPresent()) {
                logger.warn("Payment not found for refund processing, payment ID: {}", paymentId);
                return false;
            }
            
            Payment originalPayment = optionalPayment.get();
            
            // 验证退款金额
            logger.debug("Validating refund amount against original payment");
            if (refundAmount == null || refundAmount.compareTo(BigDecimal.ZERO) <= 0) {
                logger.warn("Refund amount {} must be positive for payment ID: {}", refundAmount, paymentId);
                return false;
            }
            if (refundAmount.compareTo(originalPayment.getAmount()) > 0) {
                logger.error("Refund amount {} exceeds original payment amount {}", refundAmount, originalPayment.getAmount());
                return false;
            }
            
            // 模拟与支付网关的交互
            logger.debug("Communicating with payment gateway for refund");
            Thread.sleep(1000); // 模拟网络延迟
            
            // 更新支付状态
            logger.debug("Updating payment status to REFUNDED");
            originalPayment.setStatus("REFUNDED");
            paymentRepository.save(originalPayment);
            
            long duration = System.currentTimeMillis() - startTime;
            logger.info("Successfully processed refund for payment ID: {} in {} ms", paymentId, duration);
            
            return true;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.error("Refund process interrupted for payment ID: {}", paymentId, e);
            return false;
        } catch (Exception e) {
            logger.error("Error processing refund for payment ID: {}", paymentId, e);
            return false;
        } finally {
            MDC.remove("transaction_id");
        }
    }

    /**
     * 查询退款状态 - 模拟状态查询
     */
    public String getRefundStatus(Long paymentId) {
        logger.info("Checking refund status for payment ID: {}", paymentId);
        
        try {
            Optional<Payment> optionalPayment = paymentRepository.findById(paymentId);
            
            if (!optionalPayment.isPresent()) {
                logger.warn("Payment not found when checking refund status, payment ID: {}", paymentId);
                return "NOT_FOUND";
            }
            
            Payment payment = optionalPayment.get();
            logger.info("Refund status for payment ID {}: {}", paymentId, payment.getStatus());
            return payment.getStatus();
        } catch (Exception e) {
            logger.error("Error checking refund status for payment ID: {}", paymentId, e);
            return "ERROR";
        }
    }
}
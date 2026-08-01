package com.lawyus.elk.service;

import com.lawyus.elk.entity.Payment;
import com.lawyus.elk.common.exception.ResourceNotFoundException;
import com.lawyus.elk.repository.PaymentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PaymentService {

    private static final Logger logger = LoggerFactory.getLogger(PaymentService.class);

    @Autowired
    private PaymentRepository paymentRepository;

    public Payment processPayment(Payment payment) {
        logger.debug("Processing payment for order ID: {}", payment.getOrderId());
        payment.setStatus("PROCESSED");
        return paymentRepository.save(payment);
    }

    public Payment getPaymentById(Long id) {
        logger.debug("Retrieving payment by ID: {}", id);
        return paymentRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Payment not found with ID: {}", id);
                    return new ResourceNotFoundException("Payment not found with ID: " + id);
                });
    }

    public List<Payment> getAllPayments() {
        logger.debug("Retrieving all payments from database");
        return paymentRepository.findAll();
    }

    public Payment updatePayment(Long id, Payment paymentDetails) {
        logger.debug("Updating payment with ID: {}", id);
        Payment payment = getPaymentById(id);
        payment.setOrderId(paymentDetails.getOrderId());
        payment.setAmount(paymentDetails.getAmount());
        payment.setPaymentMethod(paymentDetails.getPaymentMethod());
        payment.setStatus(paymentDetails.getStatus());
        return paymentRepository.save(payment);
    }

    public void deletePayment(Long id) {
        logger.debug("Deleting payment with ID: {}", id);
        if (!paymentRepository.existsById(id)) {
            logger.warn("Payment not found with ID: {}", id);
            throw new ResourceNotFoundException("Payment not found with ID: " + id);
        }
        paymentRepository.deleteById(id);
    }
}
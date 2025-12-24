package com.lawyus.elk.service;

import com.lawyus.elk.entity.Payment;
import com.lawyus.elk.repository.PaymentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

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
        Optional<Payment> payment = paymentRepository.findById(id);
        return payment.orElse(null);
    }

    public List<Payment> getAllPayments() {
        logger.debug("Retrieving all payments from database");
        return paymentRepository.findAll();
    }

    public Payment updatePayment(Long id, Payment paymentDetails) {
        logger.debug("Updating payment with ID: {}", id);
        Payment payment = getPaymentById(id);
        if (payment != null) {
            payment.setOrderId(paymentDetails.getOrderId());
            payment.setAmount(paymentDetails.getAmount());
            payment.setPaymentMethod(paymentDetails.getPaymentMethod());
            payment.setStatus(paymentDetails.getStatus());
            return paymentRepository.save(payment);
        }
        return null;
    }

    public void deletePayment(Long id) {
        logger.debug("Deleting payment with ID: {}", id);
        paymentRepository.deleteById(id);
    }
}
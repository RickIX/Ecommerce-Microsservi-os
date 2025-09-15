package com.tcc.microsservicos.paymentservice.controller;


import com.tcc.microsservicos.paymentservice.dto.PaymentRequestDTO;
import com.tcc.microsservicos.paymentservice.model.Payment;
import com.tcc.microsservicos.paymentservice.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController {

    private final PaymentService paymentService;

    @Autowired
    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/order/{orderId}")
    public ResponseEntity<?> processPaymentForOrder(@PathVariable Long orderId, @RequestBody PaymentRequestDTO paymentRequestDTO) {
        try {
            Payment payment = paymentService.processPayment(orderId, paymentRequestDTO);
            return ResponseEntity.ok(payment);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
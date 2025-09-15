package com.tcc.microsservicos.paymentservice.service;

import com.tcc.microsservicos.paymentservice.client.NotificationServiceClient;
import com.tcc.microsservicos.paymentservice.client.OrderServiceClient;
import com.tcc.microsservicos.paymentservice.dto.NotificationRequestDTO;
import com.tcc.microsservicos.paymentservice.dto.OrderDTO;
import com.tcc.microsservicos.paymentservice.dto.PaymentRequestDTO;
import com.tcc.microsservicos.paymentservice.model.Payment;
import com.tcc.microsservicos.paymentservice.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderServiceClient orderServiceClient;
    private final NotificationServiceClient notificationServiceClient;

    @Autowired
    public PaymentService(PaymentRepository paymentRepository,
                          OrderServiceClient orderServiceClient,
                          NotificationServiceClient notificationServiceClient) {
        this.paymentRepository = paymentRepository;
        this.orderServiceClient = orderServiceClient;
        this.notificationServiceClient = notificationServiceClient;
    }

    @Transactional
    public Payment processPayment(Long orderId, PaymentRequestDTO paymentRequestDTO) {
        OrderDTO order = orderServiceClient.getOrderById(orderId);

        if (!"PENDING".equalsIgnoreCase(order.getStatus())) {
            throw new RuntimeException("Pedido com ID: " + orderId + " não está com status PENDING. Status atual: " + order.getStatus());
        }

        Payment payment = new Payment();
        payment.setOrderId(order.getId());
        payment.setAmount(order.getTotalAmount());
        payment.setPaymentMethod(paymentRequestDTO.getPaymentMethod());
        payment.setPaymentDate(LocalDateTime.now());
        payment.setStatus("SUCCESSFUL");

        Payment savedPayment = paymentRepository.save(payment);


        orderServiceClient.updateOrderStatus(orderId, "PAID");

        try {
            NotificationRequestDTO notification = new NotificationRequestDTO(
                    "cliente@" + order.getId() + ".com",
                    "Seu pagamento do pedido #" + order.getId() + " foi confirmado com sucesso!"
            );
            notificationServiceClient.sendNotification(notification);
        } catch (Exception e) {
            System.err.println("[PAYMENT-SERVICE] Falha ao chamar notification-service: " + e.getMessage());
        }

        return savedPayment;
    }
}

package com.tcc.microsservicos.orderservice.service;

import com.tcc.microsservicos.orderservice.client.ProductServiceClient;
import com.tcc.microsservicos.orderservice.client.NotificationServiceClient;
import com.tcc.microsservicos.orderservice.dto.NotificationRequestDTO;
import com.tcc.microsservicos.orderservice.dto.OrderItemRequestDTO;
import com.tcc.microsservicos.orderservice.dto.ProductDTO;
import com.tcc.microsservicos.orderservice.model.Order;
import com.tcc.microsservicos.orderservice.model.OrderItem;
import com.tcc.microsservicos.orderservice.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductServiceClient productServiceClient;
    private final NotificationServiceClient notificationServiceClient;

    @Autowired
    public OrderService(OrderRepository orderRepository,
                        ProductServiceClient productServiceClient,
                        NotificationServiceClient notificationServiceClient) {
        this.orderRepository = orderRepository;
        this.productServiceClient = productServiceClient;
        this.notificationServiceClient = notificationServiceClient;
    }

    @Transactional
    public Order createOrder(Long userId, List<OrderItemRequestDTO> itemRequests) {
        Order order = new Order();
        order.setUserId(userId);
        order.setStatus("PENDING");

        BigDecimal totalAmount = BigDecimal.ZERO;

        for (OrderItemRequestDTO itemRequest : itemRequests) {
            ProductDTO product = productServiceClient.getProductById(itemRequest.getProductId());
            if (product == null) {
                throw new RuntimeException("Produto não encontrado com ID: " + itemRequest.getProductId());
            }

            OrderItem orderItem = new OrderItem();
            orderItem.setProductId(product.getId());
            orderItem.setQuantity(itemRequest.getQuantity());
            orderItem.setPriceAtPurchase(product.getPrice());

            order.addOrderItem(orderItem);

            totalAmount = totalAmount.add(
                    product.getPrice().multiply(BigDecimal.valueOf(itemRequest.getQuantity()))
            );
        }

        order.setTotalAmount(totalAmount);
        Order savedOrder = orderRepository.save(order);


        try {
            notificationServiceClient.sendNotification(
                    new NotificationRequestDTO(
                            "usuario.pedido." + savedOrder.getId() + "@example.com",
                            "Seu pedido #" + savedOrder.getId() + " foi criado com sucesso! Valor total: R$ " + savedOrder.getTotalAmount()
                    )
            );
        } catch (Exception e) {
            System.err.println("[ORDER-SERVICE] Falha ao chamar notification-service: " + e.getMessage());
        }

        return savedOrder;
    }

    public List<Order> getOrdersByUser(Long userId) {
        return orderRepository.findByUserId(userId);
    }

    public Optional<Order> getOrderById(Long orderId) {
        return orderRepository.findById(orderId);
    }

    public Order updateOrderStatus(Long orderId, String status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Pedido não encontrado com ID: " + orderId));
        order.setStatus(status);
        return orderRepository.save(order);
    }
}

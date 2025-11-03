package com.example.orderservice.service;

import com.example.orderservice.model.Order;
import com.example.orderservice.model.OrderEvent;
import com.example.orderservice.model.OrderStatus;
import com.example.orderservice.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final KafkaTemplate<String, OrderEvent> kafkaTemplate;

    @Value("${app.kafka.topics.new-orders}")
    private String newOrdersTopic;

    public OrderService(OrderRepository orderRepository, KafkaTemplate<String, OrderEvent> kafkaTemplate) {
        this.orderRepository = orderRepository;
        this.kafkaTemplate = kafkaTemplate;
    }

    @Transactional
    public Order createOrder(Order order) {
        Order savedOrder = orderRepository.save(order);
        OrderEvent event = createOrderEvent(savedOrder);
        String key = savedOrder.getCustomerId().toString();
        kafkaTemplate.send(newOrdersTopic, key, event);
        return savedOrder;
    }

    @Transactional
    public void updateOrderStatus(String orderNumber, OrderStatus status) {
        orderRepository.findByOrderNumber(orderNumber).ifPresent(order -> {
            order.setStatus(status);
            orderRepository.save(order);
        });
    }

    private OrderEvent createOrderEvent(Order order) {
        OrderEvent event = new OrderEvent();
        event.setEventId(UUID.randomUUID().toString());
        event.setOrderNumber(order.getOrderNumber());
        event.setCustomerId(order.getCustomerId());
        event.setCustomerEmail(order.getCustomerEmail());
        event.setTotalAmount(order.getTotalAmount());
        event.setOrderDate(order.getCreatedAt());
        event.setStatus(order.getStatus());
        return event;
    }
}
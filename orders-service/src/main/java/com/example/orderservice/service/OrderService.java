package com.example.orderservice.service;

import com.example.orderservice.dto.CreateOrderDto;
import com.example.orderservice.model.Order;
import com.example.orderservice.model.OrderStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);
    private final KafkaTemplate<String, Order> kafkaTemplate;

    @Value("${spring.kafka.topics.new-orders}")
    private String newOrdersTopic;

    public OrderService(KafkaTemplate<String, Order> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public Order createOrder (CreateOrderDto orderDto) {
        Order order = new Order();
        order.setOrderName(orderDto.getOrderName());
        order.setOrderDate(LocalDateTime.now());
        order.setOrderStatus(OrderStatus.NEW);
        kafkaTemplate.send(newOrdersTopic, order);
        log.info("Заказ создан и отправлен в payed_topic");
        return order;
    }
}
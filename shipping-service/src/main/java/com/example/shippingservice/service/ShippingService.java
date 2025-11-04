package com.example.shippingservice.service;

import com.example.shippingservice.model.Order;
import com.example.shippingservice.model.OrderStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

@Service
public class ShippingService {

    private static final Logger log = LoggerFactory.getLogger(ShippingService.class);
    private final KafkaTemplate<String, Order> kafkaTemplate;

    @Value("${spring.kafka.topics.sent-orders}")
    private String sentOrdersTopic;

    public ShippingService(KafkaTemplate<String, Order> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @KafkaListener(
            topics = "${spring.kafka.topics.paid-orders}",
            groupId = "${spring.kafka.consumer.group-id}",
            concurrency = "${spring.kafka.listener.concurrency}"
    )
    public void processOrder(
            @Payload Order order,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition) {

        log.info("Принято сообщение из топика: paid-orders");
        log.info("Процес отгрузки...");
        order.setOrderStatus(OrderStatus.SHIPPED);
        log.info("Статус оплаты изменен на SHIPPED");
        kafkaTemplate.send(sentOrdersTopic, order);
        log.info("Сообщение отправлено в sent-orders");
    }

}
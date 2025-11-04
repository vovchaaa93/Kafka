package com.example.paymentservice.service;

import com.example.paymentservice.model.Order;
import com.example.paymentservice.model.OrderStatus;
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
public class PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);
    private final KafkaTemplate<String, Order> kafkaTemplate;

    @Value("${spring.kafka.topics.paid-orders}")
    private String payedOrdersTopic;

    public PaymentService(KafkaTemplate<String, Order> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @KafkaListener(
            topics = "${spring.kafka.topics.new-orders}",
            groupId = "${spring.kafka.consumer.group-id}",
            concurrency = "${spring.kafka.listener.concurrency}"
    )
    public void processOrder(
            @Payload Order order,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition) {

        log.info("Принято сообщение из топика: new_orders");
        log.info("Процес оплаты...");
        order.setOrderStatus(OrderStatus.PAID);
        log.info("Статус оплаты изменен на PAID");
        kafkaTemplate.send(payedOrdersTopic, order);
        log.info("Сообщение отправлено в paid_orders");

    }

}
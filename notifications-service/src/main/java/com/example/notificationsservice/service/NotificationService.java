package com.example.notificationsservice.service;

import com.example.notificationsservice.model.Order;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    @KafkaListener(
            topics = "${spring.kafka.topics.sent-orders}",
            groupId = "${spring.kafka.consumer.group-id}",
            concurrency = "${spring.kafka.listener.concurrency}"
    )
    public void processShipping(
            @Payload Order Order,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition){

        log.info("Получено сообщение от sent-orders");
        log.info("Имитация отправки сообщения на почту...");
    }
}
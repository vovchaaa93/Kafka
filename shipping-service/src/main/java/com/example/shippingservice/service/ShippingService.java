package com.example.shippingservice.service;

import com.example.paymentservice.model.PaymentEvent;
import com.example.shippingservice.model.ShippingEvent;
import com.example.shippingservice.model.ShippingStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

@Service
public class ShippingService {

    private final KafkaTemplate<String, ShippingEvent> kafkaTemplate;

    @Value("${app.kafka.topics.sent-orders}")
    private String sentOrdersTopic;

    public ShippingService(KafkaTemplate<String, ShippingEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @KafkaListener(
            topics = "${app.kafka.topics.payed-orders}",
            groupId = "${spring.kafka.consumer.group-id}",
            concurrency = "${app.kafka.concurrency}"
    )
    public void processPayment(
            @Payload PaymentEvent paymentEvent,
            @Header(KafkaHeaders.RECEIVED_KEY) String key,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            Acknowledgment acknowledgment) {
        ShippingEvent shippingEvent = createShippingEvent(paymentEvent);
        kafkaTemplate.send(sentOrdersTopic, key, shippingEvent);
        acknowledgment.acknowledge();
    }

    private ShippingEvent createShippingEvent(PaymentEvent paymentEvent) {
        ShippingEvent shippingEvent = new ShippingEvent();
        shippingEvent.setOrderNumber(paymentEvent.getOrderNumber());
        shippingEvent.setCustomerId(paymentEvent.getCustomerId());
        shippingEvent.setCustomerEmail(paymentEvent.getCustomerEmail());
        shippingEvent.setTrackingNumber("TRACK-" + System.currentTimeMillis());
        shippingEvent.setShippingAddress("123 Main St, City, Country");
        shippingEvent.setStatus(ShippingStatus.SHIPPED);
        return shippingEvent;
    }
}
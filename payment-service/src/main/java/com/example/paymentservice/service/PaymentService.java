package com.example.paymentservice.service;


import com.example.orderservice.model.OrderEvent;
import com.example.paymentservice.model.PaymentEvent;
import com.example.paymentservice.model.PaymentStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

@Service
public class PaymentService {

    private final KafkaTemplate<String, PaymentEvent> kafkaTemplate;

    @Value("${app.kafka.topics.payed-orders}")
    private String payedOrdersTopic;

    public PaymentService(KafkaTemplate<String, PaymentEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @KafkaListener(
            topics = "${app.kafka.topics.new-orders}",
            groupId = "${spring.kafka.consumer.group-id}",
            concurrency = "${app.kafka.concurrency}"
    )
    public void processOrder(
            @Payload OrderEvent orderEvent,
            @Header(KafkaHeaders.RECEIVED_KEY) String key,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            Acknowledgment acknowledgment) {

        PaymentEvent paymentEvent = createPaymentEvent(orderEvent);
        kafkaTemplate.send(payedOrdersTopic, key, paymentEvent);
        acknowledgment.acknowledge();
    }

    private PaymentEvent createPaymentEvent(OrderEvent orderEvent) {
        PaymentEvent paymentEvent = new PaymentEvent();
        paymentEvent.setOrderNumber(orderEvent.getOrderNumber());
        paymentEvent.setCustomerId(orderEvent.getCustomerId());
        paymentEvent.setCustomerEmail(orderEvent.getCustomerEmail());
        paymentEvent.setAmount(orderEvent.getTotalAmount());
        paymentEvent.setPaymentId("PAY-" + System.currentTimeMillis());
        paymentEvent.setStatus(PaymentStatus.SUCCESS);
        return paymentEvent;
    }
}
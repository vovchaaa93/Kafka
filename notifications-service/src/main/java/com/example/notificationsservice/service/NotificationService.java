package com.example.notificationsservice.service;

import com.example.shippingservice.model.ShippingEvent;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    @KafkaListener(
            topics = "${app.kafka.topics.sent-orders}",
            groupId = "${spring.kafka.consumer.group-id}",
            concurrency = "${app.kafka.concurrency}"
    )
    public void processShipping(
            @Payload ShippingEvent shippingEvent,
            @Header(KafkaHeaders.RECEIVED_KEY) String key,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            Acknowledgment acknowledgment) {

        String notification = createEmailContent(shippingEvent);
        System.out.println(notification);
        acknowledgment.acknowledge();
    }

    private String createEmailContent(ShippingEvent shippingEvent) {
        return String.format("""
            Уважаемый покупатель!
            
            Ваш заказ №%s был успешно отправлен!
            
            Информация о доставке:
            • Трек номер: %s
            • Адрес доставки: %s
            • Дата отправки: %s
            
            Вы можете отслеживать статус доставки на нашем сайте.
            
            С уважением,
            Команда интернет-магазина
            """,
                shippingEvent.getOrderNumber(),
                shippingEvent.getTrackingNumber(),
                shippingEvent.getShippingAddress(),
                shippingEvent.getShippedDate()
        );
    }
}
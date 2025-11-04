package com.example.shippingservice.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaAdmin;

@Configuration
public class KafkaTopicsConfig {

    @Bean
    public KafkaAdmin.NewTopics topics() {
        return new KafkaAdmin.NewTopics(
                TopicBuilder.name("sent_orders")
                        .partitions(2)
                        .replicas(1)
                        .build(),
                TopicBuilder.name("paid_orders")
                        .partitions(2)
                        .replicas(1)
                        .build()
        );
    }
}
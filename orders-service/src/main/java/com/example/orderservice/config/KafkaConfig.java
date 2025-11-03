package com.example.orderservice.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {

    @Value("${app.kafka.topics.new-orders}")
    private String newOrdersTopic;

    @Value("${app.kafka.partitions}")
    private int partitions;

    @Bean
    public NewTopic newOrdersTopic() {
        return TopicBuilder.name(newOrdersTopic)
                .partitions(partitions)
                .replicas(1)
                .build();
    }
}
package com.saga.inventoryservice.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.support.converter.JsonMessageConverter;
import org.springframework.kafka.support.converter.RecordMessageConverter;

@Configuration
public class KafkaConfig {

    /**
     * Configures the Kafka listener factory to use a JSON message converter.
     * This allows us to automatically deserialize incoming messages
     * from JSON (bytes) into our Java DTOs.
     */
    @Bean
    public RecordMessageConverter converter() {
        return new JsonMessageConverter();
    }
}
package com.saga.orderservice.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.support.converter.JsonMessageConverter;
import org.springframework.kafka.support.converter.RecordMessageConverter;

@Configuration
public class KafkaConfig {

    // This ensures the KafkaTemplate serializes our DTOs to JSON
    @Bean
    public RecordMessageConverter converter() {
        return new JsonMessageConverter();
    }
}

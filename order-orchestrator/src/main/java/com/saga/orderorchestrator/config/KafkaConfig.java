package com.saga.orderorchestrator.config;

import com.saga.common.topics.KafkaTopic;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.support.converter.JsonMessageConverter;
import org.springframework.kafka.support.converter.RecordMessageConverter;

@Configuration
public class KafkaConfig {

    /**
     * Configures the Kafka listener factory to use a JSON message converter.
     */
    @Bean
    public RecordMessageConverter converter() {
        return new JsonMessageConverter();
    }

    /**
     * Explicitly declares all topics used by the orchestrator.
     * This ensures they exist before they are used.
     */

    // INBOUND (Replies from participants)
    @Bean
    public NewTopic orderCreatedTopic() {
        return TopicBuilder.name(KafkaTopic.ORDER_CREATED).partitions(1).replicas(1).build();
    }

    @Bean
    public NewTopic customerReplyTopic() {
        return TopicBuilder.name(KafkaTopic.CUSTOMER_REPLY).partitions(1).replicas(1).build();
    }

    @Bean
    public NewTopic paymentReplyTopic() {
        return TopicBuilder.name(KafkaTopic.PAYMENT_REPLY).partitions(1).replicas(1).build();
    }

    @Bean
    public NewTopic inventoryReplyTopic() {
        return TopicBuilder.name(KafkaTopic.INVENTORY_REPLY).partitions(1).replicas(1).build();
    }

    @Bean
    public NewTopic provisioningReplyTopic() {
        return TopicBuilder.name(KafkaTopic.PROVISIONING_REPLY).partitions(1).replicas(1).build();
    }

    // OUTBOUND (Commands to participants)
    @Bean
    public NewTopic customerCommandTopic() {
        return TopicBuilder.name(KafkaTopic.CUSTOMER_COMMANDS).partitions(1).replicas(1).build();
    }

    @Bean
    public NewTopic paymentCommandTopic() {
        return TopicBuilder.name(KafkaTopic.PAYMENT_COMMANDS).partitions(1).replicas(1).build();
    }

    @Bean
    public NewTopic inventoryCommandTopic() {
        return TopicBuilder.name(KafkaTopic.INVENTORY_COMMANDS).partitions(1).replicas(1).build();
    }

    @Bean
    public NewTopic provisioningCommandTopic() {
        return TopicBuilder.name(KafkaTopic.PROVISIONING_COMMANDS).partitions(1).replicas(1).build();
    }

    // OUTBOUND (Compensation commands)
    @Bean
    public NewTopic paymentCompensationTopic() {
        return TopicBuilder.name(KafkaTopic.PAYMENT_COMPENSATE).partitions(1).replicas(1).build();
    }

    @Bean
    public NewTopic inventoryCompensationTopic() {
        return TopicBuilder.name(KafkaTopic.INVENTORY_COMPENSATE).partitions(1).replicas(1).build();
    }

    @Bean
    public NewTopic provisioningCompensationTopic() {
        return TopicBuilder.name(KafkaTopic.PROVISIONING_COMPENSATE).partitions(1).replicas(1).build();
    }

    // OUTBOUND (Final status update)
    @Bean
    public NewTopic orderStatusUpdateTopic() {
        return TopicBuilder.name(KafkaTopic.ORDER_STATUS_UPDATE).partitions(1).replicas(1).build();
    }
}
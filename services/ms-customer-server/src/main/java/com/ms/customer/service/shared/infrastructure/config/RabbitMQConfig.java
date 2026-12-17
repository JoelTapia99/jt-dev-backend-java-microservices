package com.ms.customer.service.shared.infrastructure.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE =
            "customer.events.exchange";

    public static final String QUEUE =
            "account.customer.events.queue";

    public static final String DLQ =
            "account.customer.events.dlq";

    public static final String CREATED = "customer.created";
    public static final String UPDATED = "customer.updated";
    public static final String DELETED = "customer.deleted";

    @Bean
    public TopicExchange customerExchange() {
        return new TopicExchange(EXCHANGE, true, false);
    }

    @Bean
    public Queue customerEventsQueue() {
        return QueueBuilder.durable(QUEUE)
                .deadLetterExchange("")
                .deadLetterRoutingKey(DLQ)
                .build();
    }

    @Bean
    public Queue customerDeadLetterQueue() {
        return QueueBuilder.durable(DLQ).build();
    }

    @Bean
    public Binding customerEventsBinding() {
        return BindingBuilder
                .bind(customerEventsQueue())
                .to(customerExchange())
                .with("customer.*");
    }
}
package com.ms.customer.service.feature.customer.infrastructure.messaging;

import com.ms.customer.service.feature.customer.application.contract.CustomerEventPublisher;
import com.ms.customer.service.feature.customer.application.event.CustomerEvent;
import com.ms.customer.service.shared.infrastructure.config.RabbitMQConfig;

import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import tools.jackson.databind.json.JsonMapper;

@Component
@RequiredArgsConstructor
public class RabbitCustomerEventPublisher
        implements CustomerEventPublisher {

    private final RabbitTemplate rabbitTemplate;
    private final JsonMapper jsonMapper;

    @Override
    public void created(CustomerEvent event) {
        publish(RabbitMQConfig.CREATED, event);
    }

    @Override
    public void updated(CustomerEvent event) {
        publish(RabbitMQConfig.UPDATED, event);
    }

    @Override
    public void deleted(CustomerEvent event) {
        publish(RabbitMQConfig.DELETED, event);
    }

    private void publish(String routingKey, CustomerEvent event) {

        String payload = jsonMapper.writeValueAsString(event);

        if (TransactionSynchronizationManager
                .isSynchronizationActive()) {

            TransactionSynchronizationManager
                    .registerSynchronization(
                            new TransactionSynchronization() {

                                @Override
                                public void afterCommit() {
                                    send(routingKey, payload);
                                }
                            }
                    );

            return;
        }

        send(routingKey, payload);
    }

    private void send(String routingKey, String payload) {
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE,
                routingKey,
                payload
        );
    }
}
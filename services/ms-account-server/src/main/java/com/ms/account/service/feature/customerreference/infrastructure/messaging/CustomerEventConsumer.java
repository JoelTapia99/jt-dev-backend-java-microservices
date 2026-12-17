package com.ms.account.service.feature.customerreference.infrastructure.messaging;

import com.ms.account.service.feature.customerreference.application.dto.CustomerEvent;
import com.ms.account.service.feature.customerreference.application.service.CustomerReferenceService;
import com.ms.account.service.shared.infrastructure.config.RabbitMQConfig;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import tools.jackson.databind.json.JsonMapper;

@Slf4j
@Component
@RequiredArgsConstructor
public class CustomerEventConsumer {

    private final JsonMapper jsonMapper;
    private final CustomerReferenceService customerReferenceService;

    @RabbitListener(queues = RabbitMQConfig.QUEUE)
    public void consume(
            String payload,
            @Header(AmqpHeaders.RECEIVED_ROUTING_KEY)
            String routingKey
    ) {

        CustomerEvent event = jsonMapper.readValue(
                payload,
                CustomerEvent.class
        );

        switch (routingKey) {

            case RabbitMQConfig.CREATED,
                 RabbitMQConfig.UPDATED ->
                    customerReferenceService.synchronize(event);

            case RabbitMQConfig.DELETED ->
                    customerReferenceService.deactivate(event);

            default ->
                    throw new IllegalArgumentException(
                            "Unsupported event: " + routingKey
                    );
        }

        log.info(
                "Customer event processed: {}, customerId: {}",
                routingKey,
                event.customerId()
        );
    }
}
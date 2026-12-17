package com.ms.customer.service.feature.customer.application.event;

import com.ms.customer.service.feature.customer.domain.model.Customer;

import java.util.UUID;

public record CustomerEvent(
        UUID customerId,
        String name,
        boolean active
) {

    public static CustomerEvent from(Customer customer) {
        return new CustomerEvent(
                customer.getCustomerId(),
                customer.getName(),
                customer.isActive()
        );
    }
}
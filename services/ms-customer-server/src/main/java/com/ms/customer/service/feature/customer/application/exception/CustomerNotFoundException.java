package com.ms.customer.service.feature.customer.application.exception;

import com.ms.customer.service.shared.application.exception.ResourceNotFoundException;

import java.util.UUID;

public class CustomerNotFoundException
        extends ResourceNotFoundException {

    public CustomerNotFoundException(UUID customerId) {
        super("No se encontró el cliente: " + customerId);
    }
}
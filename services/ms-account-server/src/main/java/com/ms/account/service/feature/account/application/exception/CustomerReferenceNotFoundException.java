package com.ms.account.service.feature.account.application.exception;

import com.ms.account.service.shared.application.exception.ResourceNotFoundException;

import java.util.UUID;

public class CustomerReferenceNotFoundException
        extends ResourceNotFoundException {

    public CustomerReferenceNotFoundException(UUID customerId) {
        super("No se encontró la referencia del cliente: " + customerId);
    }
}
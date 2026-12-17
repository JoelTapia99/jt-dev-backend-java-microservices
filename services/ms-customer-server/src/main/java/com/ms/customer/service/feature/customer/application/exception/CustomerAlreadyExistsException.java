package com.ms.customer.service.feature.customer.application.exception;

import com.ms.customer.service.shared.application.exception.ResourceConflictException;

public class CustomerAlreadyExistsException
        extends ResourceConflictException {

    public CustomerAlreadyExistsException(String identification) {
        super("Ya existe un cliente con la identificación: "
                + identification);
    }
}
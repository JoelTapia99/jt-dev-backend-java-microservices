package com.ms.customer.service.feature.customer.domain.exception;

import com.ms.customer.service.shared.domain.exception.DomainException;

public class InvalidCustomerException extends DomainException {

    public InvalidCustomerException(String message) {
        super(message);
    }
}
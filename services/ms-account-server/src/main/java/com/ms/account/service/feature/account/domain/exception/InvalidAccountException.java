package com.ms.account.service.feature.account.domain.exception;

import com.ms.account.service.shared.domain.exception.DomainException;

public class InvalidAccountException extends DomainException {

    public InvalidAccountException(String message) {
        super(message);
    }
}
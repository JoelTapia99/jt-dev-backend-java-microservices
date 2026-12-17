package com.ms.account.service.feature.transaction.domain.exception;

import com.ms.account.service.shared.domain.exception.DomainException;

public class InvalidTransactionException extends DomainException {

    public InvalidTransactionException(String message) {
        super(message);
    }
}
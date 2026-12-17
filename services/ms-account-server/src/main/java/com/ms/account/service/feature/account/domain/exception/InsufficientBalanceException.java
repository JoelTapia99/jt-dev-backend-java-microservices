package com.ms.account.service.feature.account.domain.exception;

import com.ms.account.service.shared.domain.exception.DomainException;

public class InsufficientBalanceException extends DomainException {

    public InsufficientBalanceException() {
        super("Saldo no disponible");
    }
}
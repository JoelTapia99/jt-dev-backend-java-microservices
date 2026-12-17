package com.ms.account.service.feature.account.application.exception;

import com.ms.account.service.shared.application.exception.ResourceConflictException;

public class AccountAlreadyExistsException
        extends ResourceConflictException {

    public AccountAlreadyExistsException(String accountNumber) {
        super("Ya existe una cuenta con el número: " + accountNumber);
    }
}
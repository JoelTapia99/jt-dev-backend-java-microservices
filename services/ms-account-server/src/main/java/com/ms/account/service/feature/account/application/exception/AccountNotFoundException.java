package com.ms.account.service.feature.account.application.exception;

import com.ms.account.service.shared.application.exception.ResourceNotFoundException;

import java.util.UUID;

public class AccountNotFoundException
        extends ResourceNotFoundException {

    public AccountNotFoundException(UUID id) {
        super("No se encontró la cuenta: " + id);
    }
}
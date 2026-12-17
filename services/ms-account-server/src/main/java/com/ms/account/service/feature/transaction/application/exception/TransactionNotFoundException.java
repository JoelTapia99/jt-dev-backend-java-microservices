package com.ms.account.service.feature.transaction.application.exception;

import com.ms.account.service.shared.application.exception.ResourceNotFoundException;

import java.util.UUID;

public class TransactionNotFoundException
        extends ResourceNotFoundException {

    public TransactionNotFoundException(UUID id) {
        super("No se encontró el movimiento: " + id);
    }
}
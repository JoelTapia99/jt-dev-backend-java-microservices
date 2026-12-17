package com.ms.account.service.feature.account.application.exception;

import com.ms.account.service.shared.application.exception.ResourceConflictException;

public class AccountDeletionException
        extends ResourceConflictException {

    public AccountDeletionException() {
        super("No se puede eliminar una cuenta con saldo disponible");
    }
}
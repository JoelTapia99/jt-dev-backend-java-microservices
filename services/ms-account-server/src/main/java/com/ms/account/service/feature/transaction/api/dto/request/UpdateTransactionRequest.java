package com.ms.account.service.feature.transaction.api.dto.request;

import com.ms.account.service.feature.transaction.domain.enums.TransactionType;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record UpdateTransactionRequest(

        @NotNull(message = "El tipo de movimiento es obligatorio")
        TransactionType transactionType,

        @NotNull(message = "El valor del movimiento es obligatorio")
        @Digits(integer = 17, fraction = 2)
        BigDecimal amount
) {
}
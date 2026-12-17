package com.ms.account.service.feature.transaction.application.dto;

import com.ms.account.service.feature.transaction.domain.enums.TransactionType;

import java.math.BigDecimal;

public record UpdateTransactionCommand(
        TransactionType transactionType,
        BigDecimal amount
) {
}
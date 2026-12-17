package com.ms.account.service.feature.transaction.application.dto;

import com.ms.account.service.feature.transaction.domain.enums.TransactionType;

import java.math.BigDecimal;
import java.util.UUID;

public record CreateTransactionCommand(
        UUID accountId,
        TransactionType transactionType,
        BigDecimal amount
) {
}
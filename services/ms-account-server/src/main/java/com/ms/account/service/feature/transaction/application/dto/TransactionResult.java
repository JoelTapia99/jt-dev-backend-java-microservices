package com.ms.account.service.feature.transaction.application.dto;

import com.ms.account.service.feature.transaction.domain.enums.TransactionType;
import com.ms.account.service.feature.transaction.domain.model.Transaction;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record TransactionResult(
        UUID id,
        UUID accountId,
        Instant date,
        TransactionType transactionType,
        BigDecimal amount,
        BigDecimal balance
) {

    public static TransactionResult from(Transaction transaction) {

        return new TransactionResult(
                transaction.getId(),
                transaction.getAccountId(),
                transaction.getDate(),
                transaction.getTransactionType(),
                transaction.getAmount(),
                transaction.getBalance()
        );
    }
}
package com.ms.account.service.feature.report.application.dto;

import com.ms.account.service.feature.transaction.domain.enums.TransactionType;
import com.ms.account.service.feature.transaction.domain.model.Transaction;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record TransactionReportResult(
        UUID id,
        Instant date,
        TransactionType transactionType,
        BigDecimal amount,
        BigDecimal balance
) {

    public static TransactionReportResult from(
            Transaction transaction
    ) {
        return new TransactionReportResult(
                transaction.getId(),
                transaction.getDate(),
                transaction.getTransactionType(),
                transaction.getAmount(),
                transaction.getBalance()
        );
    }
}
package com.ms.account.service.feature.report.application.dto;

import com.ms.account.service.feature.account.domain.enums.AccountType;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record AccountReportResult(
        UUID accountId,
        String accountNumber,
        AccountType accountType,
        boolean active,
        BigDecimal initialBalance,
        BigDecimal openingBalance,
        BigDecimal closingBalance,
        BigDecimal availableBalance,
        BigDecimal totalDeposits,
        BigDecimal totalWithdrawals,
        List<TransactionReportResult> transactions
) {
}
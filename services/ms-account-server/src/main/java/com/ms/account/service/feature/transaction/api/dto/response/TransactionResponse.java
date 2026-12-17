package com.ms.account.service.feature.transaction.api.dto.response;

import com.ms.account.service.feature.transaction.domain.enums.TransactionType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record TransactionResponse(
        UUID id,
        UUID accountId,
        Instant date,
        TransactionType transactionType,
        BigDecimal amount,
        BigDecimal balance
) {
}
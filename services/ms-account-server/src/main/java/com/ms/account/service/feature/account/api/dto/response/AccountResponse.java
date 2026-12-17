package com.ms.account.service.feature.account.api.dto.response;

import com.ms.account.service.feature.account.domain.enums.AccountType;

import java.math.BigDecimal;
import java.util.UUID;

public record AccountResponse(
        UUID id,
        UUID customerId,
        String accountNumber,
        AccountType accountType,
        BigDecimal initialBalance,
        BigDecimal availableBalance,
        boolean active
) {
}
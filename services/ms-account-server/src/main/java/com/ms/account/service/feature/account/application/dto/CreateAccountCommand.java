package com.ms.account.service.feature.account.application.dto;

import com.ms.account.service.feature.account.domain.enums.AccountType;

import java.math.BigDecimal;
import java.util.UUID;

public record CreateAccountCommand(
        UUID customerId,
        String accountNumber,
        AccountType accountType,
        BigDecimal initialBalance,
        boolean active
) {
}
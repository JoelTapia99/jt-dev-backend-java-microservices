package com.ms.account.service.feature.account.application.dto;

import com.ms.account.service.feature.account.domain.enums.AccountType;
import com.ms.account.service.feature.account.domain.model.Account;

import java.math.BigDecimal;
import java.util.UUID;

public record AccountResult(
        UUID id,
        UUID customerId,
        String accountNumber,
        AccountType accountType,
        BigDecimal initialBalance,
        BigDecimal availableBalance,
        boolean active
) {

    public static AccountResult from(Account account) {
        return new AccountResult(
                account.getId(),
                account.getCustomerId(),
                account.getAccountNumber(),
                account.getAccountType(),
                account.getInitialBalance(),
                account.getAvailableBalance(),
                account.isActive()
        );
    }
}
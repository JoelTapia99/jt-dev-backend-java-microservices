package com.ms.account.service.feature.account.application.dto;

import com.ms.account.service.feature.account.domain.enums.AccountType;

public record UpdateAccountCommand(
        AccountType accountType,
        boolean active
) {
}
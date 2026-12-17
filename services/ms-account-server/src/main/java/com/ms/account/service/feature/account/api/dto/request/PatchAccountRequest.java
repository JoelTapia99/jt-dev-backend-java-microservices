package com.ms.account.service.feature.account.api.dto.request;

import com.ms.account.service.feature.account.domain.enums.AccountType;

public record PatchAccountRequest(
        AccountType accountType,
        Boolean active
) {
}
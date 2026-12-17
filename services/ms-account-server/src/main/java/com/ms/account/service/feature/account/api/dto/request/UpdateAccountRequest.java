package com.ms.account.service.feature.account.api.dto.request;

import com.ms.account.service.feature.account.domain.enums.AccountType;
import jakarta.validation.constraints.NotNull;

public record UpdateAccountRequest(

        @NotNull(message = "El tipo de cuenta es obligatorio")
        AccountType accountType,

        @NotNull(message = "El estado es obligatorio")
        Boolean active
) {
}
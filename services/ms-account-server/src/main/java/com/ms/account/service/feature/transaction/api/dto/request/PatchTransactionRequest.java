package com.ms.account.service.feature.transaction.api.dto.request;

import com.ms.account.service.feature.transaction.domain.enums.TransactionType;
import jakarta.validation.constraints.Digits;

import java.math.BigDecimal;

public record PatchTransactionRequest(

        TransactionType transactionType,

        @Digits(integer = 17, fraction = 2)
        BigDecimal amount
) {
}
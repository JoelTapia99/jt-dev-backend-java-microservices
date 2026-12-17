package com.ms.account.service.feature.account.api.dto.request;

import com.ms.account.service.feature.account.domain.enums.AccountType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.UUID;

public record CreateAccountRequest(

        @NotNull(message = "El cliente es obligatorio")
        UUID customerId,

        @NotBlank(message = "El número de cuenta es obligatorio")
        @Pattern(
                regexp = "[0-9]{6,20}",
                message = "El número de cuenta debe contener entre 6 y 20 dígitos"
        )
        String accountNumber,

        @NotNull(message = "El tipo de cuenta es obligatorio")
        AccountType accountType,

        @NotNull(message = "El saldo inicial es obligatorio")
        @DecimalMin(
                value = "0.00",
                message = "El saldo inicial no puede ser negativo"
        )
        @Digits(integer = 17, fraction = 2)
        BigDecimal initialBalance,

        @NotNull(message = "El estado es obligatorio")
        Boolean active
) {
}
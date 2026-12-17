package com.ms.account.service.feature.account.domain.model;

import com.ms.account.service.feature.account.domain.enums.AccountType;
import com.ms.account.service.feature.account.domain.exception.InsufficientBalanceException;
import com.ms.account.service.feature.account.domain.exception.InvalidAccountException;
import lombok.Getter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.UUID;

@Getter
public class Account {

    private final UUID id;
    private final UUID customerId;
    private final String accountNumber;
    private final BigDecimal initialBalance;
    private final Long version;
    private AccountType accountType;
    private BigDecimal availableBalance;
    private boolean active;

    private Account(
            UUID id,
            UUID customerId,
            String accountNumber,
            AccountType accountType,
            BigDecimal initialBalance,
            BigDecimal availableBalance,
            boolean active,
            Long version
    ) {
        if (id == null) {
            throw new InvalidAccountException(
                    "El ID de la cuenta es obligatorio"
            );
        }

        if (customerId == null) {
            throw new InvalidAccountException(
                    "El ID del cliente es obligatorio"
            );
        }

        if (accountType == null) {
            throw new InvalidAccountException(
                    "El tipo de cuenta es obligatorio"
            );
        }

        this.id = id;
        this.customerId = customerId;
        this.accountNumber = normalizeAccountNumber(accountNumber);
        this.accountType = accountType;

        this.initialBalance = validateBalance(initialBalance);
        this.availableBalance = validateBalance(availableBalance);

        this.active = active;
        this.version = version;
    }

    public static Account create(
            UUID customerId,
            String accountNumber,
            AccountType accountType,
            BigDecimal initialBalance,
            boolean active
    ) {
        return new Account(
                UUID.randomUUID(),
                customerId,
                accountNumber,
                accountType,
                initialBalance,
                initialBalance,
                active,
                null
        );
    }

    public static Account restore(
            UUID id,
            UUID customerId,
            String accountNumber,
            AccountType accountType,
            BigDecimal initialBalance,
            BigDecimal availableBalance,
            boolean active,
            Long version
    ) {
        return new Account(
                id,
                customerId,
                accountNumber,
                accountType,
                initialBalance,
                availableBalance,
                active,
                version
        );
    }

    public void update(
            AccountType accountType,
            boolean active
    ) {
        if (accountType == null) {
            throw new InvalidAccountException(
                    "El tipo de cuenta es obligatorio"
            );
        }

        this.accountType = accountType;
        this.active = active;
    }

    public void deposit(BigDecimal amount) {
        validateActive();

        BigDecimal validAmount = validateAmount(amount);

        this.availableBalance = validateBalance(
                this.availableBalance.add(validAmount)
        );
    }

    public void withdraw(BigDecimal amount) {
        validateActive();

        BigDecimal validAmount = validateAmount(amount);

        if (this.availableBalance.compareTo(validAmount) < 0) {
            throw new InsufficientBalanceException();
        }

        this.availableBalance =
                this.availableBalance.subtract(validAmount);
    }

    public void activate() {
        this.active = true;
    }

    public void deactivate() {
        this.active = false;
    }

    public static String normalizeAccountNumber(String accountNumber) {
        if (accountNumber == null
                || !accountNumber.strip().matches("[0-9]{6,20}")) {
            throw new InvalidAccountException(
                    "El número de cuenta debe contener entre 6 y 20 dígitos"
            );
        }

        return accountNumber.strip();
    }

    private void validateActive() {
        if (!this.active) {
            throw new InvalidAccountException(
                    "La cuenta se encuentra inactiva"
            );
        }
    }

    private static BigDecimal validateAmount(BigDecimal amount) {
        BigDecimal normalized = normalizeMoney(amount);

        if (normalized.signum() <= 0) {
            throw new InvalidAccountException(
                    "El valor debe ser mayor a cero"
            );
        }

        return normalized;
    }

    private static BigDecimal validateBalance(BigDecimal balance) {
        BigDecimal normalized = normalizeMoney(balance);

        if (normalized.signum() < 0) {
            throw new InvalidAccountException(
                    "El saldo no puede ser negativo"
            );
        }

        return normalized;
    }

    private static BigDecimal normalizeMoney(BigDecimal value) {
        if (value == null) {
            throw new InvalidAccountException(
                    "El valor monetario es obligatorio"
            );
        }

        try {
            BigDecimal normalized = value.setScale(
                    2,
                    RoundingMode.UNNECESSARY
            );

            if (normalized.precision() > 19) {
                throw new InvalidAccountException(
                        "El valor monetario supera el máximo permitido"
                );
            }

            return normalized;

        } catch (ArithmeticException exception) {
            throw new InvalidAccountException(
                    "El valor monetario admite máximo dos decimales"
            );
        }
    }
}
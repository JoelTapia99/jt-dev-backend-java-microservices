package com.ms.account.service.feature.transaction.domain.model;

import com.ms.account.service.feature.transaction.domain.enums.TransactionType;
import com.ms.account.service.feature.transaction.domain.exception.InvalidTransactionException;
import lombok.Getter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.UUID;

@Getter
public class Transaction {

    private final UUID id;
    private final UUID accountId;
    private final Instant date;
    private final long sequence;

    private TransactionType transactionType;
    private BigDecimal amount;
    private BigDecimal balance;

    private Transaction(
            UUID id,
            UUID accountId,
            Instant date,
            TransactionType transactionType,
            BigDecimal amount,
            BigDecimal balance,
            long sequence
    ) {
        if (id == null) {
            throw new InvalidTransactionException(
                    "El ID del movimiento es obligatorio"
            );
        }

        if (accountId == null) {
            throw new InvalidTransactionException(
                    "El ID de la cuenta es obligatorio"
            );
        }

        if (date == null) {
            throw new InvalidTransactionException(
                    "La fecha del movimiento es obligatoria"
            );
        }

        if (sequence <= 0) {
            throw new InvalidTransactionException(
                    "La secuencia del movimiento no es válida"
            );
        }

        this.id = id;
        this.accountId = accountId;
        this.date = date;
        this.sequence = sequence;

        this.update(transactionType, amount);
        this.updateBalance(balance);
    }

    public static Transaction create(
            UUID accountId,
            TransactionType transactionType,
            BigDecimal amount,
            BigDecimal balance,
            long sequence
    ) {
        return new Transaction(
                UUID.randomUUID(),
                accountId,
                Instant.now(),
                transactionType,
                amount,
                balance,
                sequence
        );
    }

    public static Transaction restore(
            UUID id,
            UUID accountId,
            Instant date,
            TransactionType transactionType,
            BigDecimal amount,
            BigDecimal balance,
            long sequence
    ) {
        return new Transaction(
                id,
                accountId,
                date,
                transactionType,
                amount,
                balance,
                sequence
        );
    }

    public void update(
            TransactionType transactionType,
            BigDecimal amount
    ) {
        if (transactionType == null) {
            throw new InvalidTransactionException(
                    "El tipo de movimiento es obligatorio"
            );
        }

        BigDecimal normalized = normalizeMoney(amount);

        if (normalized.signum() == 0) {
            throw new InvalidTransactionException(
                    "El valor del movimiento no puede ser cero"
            );
        }

        if (transactionType == TransactionType.DEPOSIT
                && normalized.signum() < 0) {
            throw new InvalidTransactionException(
                    "El valor de un depósito debe ser positivo"
            );
        }

        if (transactionType == TransactionType.WITHDRAWAL
                && normalized.signum() > 0) {
            throw new InvalidTransactionException(
                    "El valor de un retiro debe ser negativo"
            );
        }

        this.transactionType = transactionType;
        this.amount = normalized;
    }

    public void updateBalance(BigDecimal balance) {

        BigDecimal normalized = normalizeMoney(balance);

        if (normalized.signum() < 0) {
            throw new InvalidTransactionException(
                    "El saldo no puede ser negativo"
            );
        }

        this.balance = normalized;
    }

    private static BigDecimal normalizeMoney(BigDecimal value) {

        if (value == null) {
            throw new InvalidTransactionException(
                    "El valor monetario es obligatorio"
            );
        }

        try {
            BigDecimal normalized = value.setScale(
                    2,
                    RoundingMode.UNNECESSARY
            );

            if (normalized.precision() > 19) {
                throw new InvalidTransactionException(
                        "El valor monetario supera el máximo permitido"
                );
            }

            return normalized;

        } catch (ArithmeticException exception) {
            throw new InvalidTransactionException(
                    "El valor monetario admite máximo dos decimales"
            );
        }
    }
}
package com.ms.account.service.feature.transaction.domain.model;

import com.ms.account.service.feature.transaction.domain.enums.TransactionType;
import com.ms.account.service.feature.transaction.domain.exception.InvalidTransactionException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class TransactionTest {

    @Test
    void shouldCreateDepositSuccessfully() {

        Transaction transaction = Transaction.create(
                UUID.randomUUID(),
                TransactionType.DEPOSIT,
                new BigDecimal("500.00"),
                new BigDecimal("1500.00"),
                1L
        );

        assertNotNull(transaction.getId());
        assertNotNull(transaction.getDate());
        assertEquals(TransactionType.DEPOSIT,
                transaction.getTransactionType());
        assertEquals(new BigDecimal("500.00"),
                transaction.getAmount());
        assertEquals(new BigDecimal("1500.00"),
                transaction.getBalance());
    }

    @Test
    void shouldCreateWithdrawalSuccessfully() {

        Transaction transaction = Transaction.create(
                UUID.randomUUID(),
                TransactionType.WITHDRAWAL,
                new BigDecimal("-250.00"),
                new BigDecimal("750.00"),
                1L
        );

        assertEquals(
                new BigDecimal("-250.00"),
                transaction.getAmount()
        );
    }

    @Test
    void shouldRejectZeroAmount() {

        assertThrows(
                InvalidTransactionException.class,
                () -> create(
                        TransactionType.DEPOSIT,
                        BigDecimal.ZERO
                )
        );
    }

    @Test
    void shouldRejectNegativeDeposit() {

        assertThrows(
                InvalidTransactionException.class,
                () -> create(
                        TransactionType.DEPOSIT,
                        new BigDecimal("-100.00")
                )
        );
    }

    @Test
    void shouldRejectPositiveWithdrawal() {

        assertThrows(
                InvalidTransactionException.class,
                () -> create(
                        TransactionType.WITHDRAWAL,
                        new BigDecimal("100.00")
                )
        );
    }

    @Test
    void shouldRejectInvalidPrecision() {

        assertThrows(
                InvalidTransactionException.class,
                () -> create(
                        TransactionType.DEPOSIT,
                        new BigDecimal("10.123")
                )
        );
    }

    @Test
    void shouldUpdateTransactionSuccessfully() {

        Transaction transaction = create(
                TransactionType.DEPOSIT,
                new BigDecimal("100.00")
        );

        transaction.update(
                TransactionType.WITHDRAWAL,
                new BigDecimal("-50.00")
        );

        assertEquals(
                TransactionType.WITHDRAWAL,
                transaction.getTransactionType()
        );

        assertEquals(
                new BigDecimal("-50.00"),
                transaction.getAmount()
        );
    }

    @Test
    void shouldRejectNegativeBalance() {

        Transaction transaction = create(
                TransactionType.DEPOSIT,
                new BigDecimal("100.00")
        );

        assertThrows(
                InvalidTransactionException.class,
                () -> transaction.updateBalance(
                        new BigDecimal("-100.00")
                )
        );
    }

    private Transaction create(
            TransactionType type,
            BigDecimal amount
    ) {
        return Transaction.create(
                UUID.randomUUID(),
                type,
                amount,
                new BigDecimal("1000.00"),
                1L
        );
    }
}
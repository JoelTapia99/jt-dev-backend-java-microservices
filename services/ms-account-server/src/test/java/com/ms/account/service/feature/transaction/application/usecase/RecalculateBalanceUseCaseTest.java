package com.ms.account.service.feature.transaction.application.usecase;

import com.ms.account.service.feature.account.application.repository.AccountRepository;
import com.ms.account.service.feature.account.domain.enums.AccountType;
import com.ms.account.service.feature.account.domain.exception.InsufficientBalanceException;
import com.ms.account.service.feature.account.domain.model.Account;
import com.ms.account.service.feature.transaction.application.repository.TransactionRepository;
import com.ms.account.service.feature.transaction.domain.enums.TransactionType;
import com.ms.account.service.feature.transaction.domain.model.Transaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RecalculateBalanceUseCaseTest {

    private AccountRepository accountRepository;
    private TransactionRepository transactionRepository;
    private RecalculateBalanceUseCase useCase;
    private Account account;

    @BeforeEach
    void setUp() {

        accountRepository = mock(AccountRepository.class);
        transactionRepository = mock(TransactionRepository.class);

        useCase = new RecalculateBalanceUseCase(
                accountRepository,
                transactionRepository
        );

        account = Account.create(
                UUID.randomUUID(),
                "478758",
                AccountType.SAVINGS,
                new BigDecimal("1000.00"),
                true
        );
    }

    @Test
    void shouldRecalculateHistoricalBalances() {

        Transaction deposit = Transaction.create(
                account.getId(),
                TransactionType.DEPOSIT,
                new BigDecimal("500.00"),
                new BigDecimal("1500.00"),
                1L
        );

        Transaction withdrawal = Transaction.create(
                account.getId(),
                TransactionType.WITHDRAWAL,
                new BigDecimal("-300.00"),
                new BigDecimal("1200.00"),
                2L
        );

        deposit.update(
                TransactionType.DEPOSIT,
                new BigDecimal("800.00")
        );

        useCase.execute(
                account,
                List.of(deposit, withdrawal)
        );

        assertEquals(
                new BigDecimal("1800.00"),
                deposit.getBalance()
        );

        assertEquals(
                new BigDecimal("1500.00"),
                withdrawal.getBalance()
        );

        ArgumentCaptor<Account> captor =
                ArgumentCaptor.forClass(Account.class);

        verify(accountRepository).save(captor.capture());

        assertEquals(
                new BigDecimal("1500.00"),
                captor.getValue().getAvailableBalance()
        );

        verify(transactionRepository)
                .saveAll(List.of(deposit, withdrawal));
    }

    @Test
    void shouldRejectHistoryWithInsufficientBalance() {

        Transaction withdrawal = Transaction.create(
                account.getId(),
                TransactionType.WITHDRAWAL,
                new BigDecimal("-1500.00"),
                BigDecimal.ZERO,
                1L
        );

        assertThrows(
                InsufficientBalanceException.class,
                () -> useCase.execute(
                        account,
                        List.of(withdrawal)
                )
        );

        verify(accountRepository, never())
                .save(any(Account.class));

        verify(transactionRepository, never())
                .saveAll(anyList());
    }
}
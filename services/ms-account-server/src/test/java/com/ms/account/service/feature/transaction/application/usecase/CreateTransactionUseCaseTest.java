package com.ms.account.service.feature.transaction.application.usecase;

import com.ms.account.service.feature.account.application.repository.AccountRepository;
import com.ms.account.service.feature.account.domain.enums.AccountType;
import com.ms.account.service.feature.account.domain.exception.InsufficientBalanceException;
import com.ms.account.service.feature.account.domain.model.Account;
import com.ms.account.service.feature.transaction.application.dto.CreateTransactionCommand;
import com.ms.account.service.feature.transaction.application.dto.TransactionResult;
import com.ms.account.service.feature.transaction.application.repository.TransactionRepository;
import com.ms.account.service.feature.transaction.domain.enums.TransactionType;
import com.ms.account.service.feature.transaction.domain.model.Transaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class CreateTransactionUseCaseTest {

    private AccountRepository accountRepository;
    private TransactionRepository transactionRepository;
    private CreateTransactionUseCase useCase;
    private Account account;

    @BeforeEach
    void setUp() {

        accountRepository = mock(AccountRepository.class);
        transactionRepository = mock(TransactionRepository.class);

        useCase = new CreateTransactionUseCase(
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

        when(accountRepository.findByIdForUpdate(account.getId()))
                .thenReturn(Optional.of(account));
    }

    @Test
    void shouldDepositAndUpdateAccountBalance() {

        when(transactionRepository.save(any(Transaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        TransactionResult result = useCase.execute(
                new CreateTransactionCommand(
                        account.getId(),
                        TransactionType.DEPOSIT,
                        new BigDecimal("500.00")
                )
        );

        assertEquals(
                new BigDecimal("1500.00"),
                account.getAvailableBalance()
        );

        assertEquals(
                new BigDecimal("1500.00"),
                result.balance()
        );

        verify(accountRepository).save(account);
        verify(transactionRepository).save(any(Transaction.class));
    }

    @Test
    void shouldWithdrawAndUpdateAccountBalance() {

        when(transactionRepository.save(any(Transaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        TransactionResult result = useCase.execute(
                new CreateTransactionCommand(
                        account.getId(),
                        TransactionType.WITHDRAWAL,
                        new BigDecimal("-250.00")
                )
        );

        assertEquals(
                new BigDecimal("750.00"),
                result.balance()
        );

        verify(accountRepository).save(account);
        verify(transactionRepository).save(any(Transaction.class));
    }

    @Test
    void shouldRejectWithdrawalWithInsufficientBalance() {

        InsufficientBalanceException exception =
                assertThrows(
                        InsufficientBalanceException.class,
                        () -> useCase.execute(
                                new CreateTransactionCommand(
                                        account.getId(),
                                        TransactionType.WITHDRAWAL,
                                        new BigDecimal("-1500.00")
                                )
                        )
                );

        assertEquals(
                "Saldo no disponible",
                exception.getMessage()
        );

        assertEquals(
                new BigDecimal("1000.00"),
                account.getAvailableBalance()
        );

        verify(accountRepository, never())
                .save(any(Account.class));

        verify(transactionRepository, never())
                .save(any(Transaction.class));
    }
}
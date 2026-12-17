package com.ms.account.service.feature.report.application.usecase;

import com.ms.account.service.feature.account.application.repository.AccountRepository;
import com.ms.account.service.feature.account.domain.enums.AccountType;
import com.ms.account.service.feature.account.domain.model.Account;
import com.ms.account.service.feature.customerreference.application.repository.CustomerReferenceRepository;
import com.ms.account.service.feature.customerreference.domain.model.CustomerReference;
import com.ms.account.service.feature.report.application.dto.AccountReportResult;
import com.ms.account.service.feature.report.application.dto.AccountStatementResult;
import com.ms.account.service.feature.report.domain.model.DateRange;
import com.ms.account.service.feature.transaction.application.repository.TransactionRepository;
import com.ms.account.service.feature.transaction.domain.enums.TransactionType;
import com.ms.account.service.feature.transaction.domain.model.Transaction;
import com.ms.account.service.shared.application.exception.ResourceNotFoundException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GenerateAccountStatementUseCaseTest {

    private CustomerReferenceRepository customerRepository;
    private AccountRepository accountRepository;
    private TransactionRepository transactionRepository;

    private GenerateAccountStatementUseCase useCase;

    @BeforeEach
    void setUp() {

        customerRepository = mock(CustomerReferenceRepository.class);
        accountRepository = mock(AccountRepository.class);
        transactionRepository = mock(TransactionRepository.class);

        useCase = new GenerateAccountStatementUseCase(
                customerRepository,
                accountRepository,
                transactionRepository
        );
    }

    @Test
    void shouldGenerateAccountStatement() {

        UUID customerId = UUID.randomUUID();
        UUID accountId = UUID.randomUUID();

        CustomerReference customer = new CustomerReference(
                customerId,
                "Jose Lema",
                true
        );

        Account account = Account.restore(
                accountId,
                customerId,
                "478758",
                AccountType.SAVINGS,
                new BigDecimal("1000.00"),
                new BigDecimal("1200.00"),
                true,
                2L
        );

        Transaction deposit = Transaction.restore(
                UUID.randomUUID(),
                accountId,
                Instant.parse("2026-12-10T12:00:00Z"),
                TransactionType.DEPOSIT,
                new BigDecimal("500.00"),
                new BigDecimal("1500.00"),
                1L
        );

        Transaction withdrawal = Transaction.restore(
                UUID.randomUUID(),
                accountId,
                Instant.parse("2026-12-12T12:00:00Z"),
                TransactionType.WITHDRAWAL,
                new BigDecimal("-300.00"),
                new BigDecimal("1200.00"),
                2L
        );

        when(customerRepository.findById(customerId))
                .thenReturn(Optional.of(customer));

        when(accountRepository.findAllByCustomerId(customerId))
                .thenReturn(List.of(account));

        when(transactionRepository.findAllByAccountId(accountId))
                .thenReturn(List.of(deposit, withdrawal));

        AccountStatementResult result = useCase.execute(
                customerId,
                DateRange.parse("2026-12-01,2026-12-17")
        );

        assertEquals("Jose Lema", result.customerName());
        assertEquals(1, result.accounts().size());

        AccountReportResult report = result.accounts().getFirst();

        assertEquals(
                new BigDecimal("1000.00"),
                report.openingBalance()
        );

        assertEquals(
                new BigDecimal("500.00"),
                report.totalDeposits()
        );

        assertEquals(
                new BigDecimal("300.00"),
                report.totalWithdrawals()
        );

        assertEquals(
                new BigDecimal("1200.00"),
                report.closingBalance()
        );

        assertEquals(2, report.transactions().size());
    }

    @Test
    void shouldRejectUnknownCustomer() {

        UUID customerId = UUID.randomUUID();

        when(customerRepository.findById(customerId))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> useCase.execute(
                        customerId,
                        DateRange.parse("2026-12-01,2026-12-17")
                )
        );

        verifyNoInteractions(
                accountRepository,
                transactionRepository
        );
    }
}
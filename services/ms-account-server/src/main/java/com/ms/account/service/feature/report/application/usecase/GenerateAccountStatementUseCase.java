package com.ms.account.service.feature.report.application.usecase;

import com.ms.account.service.feature.account.application.repository.AccountRepository;
import com.ms.account.service.feature.account.domain.model.Account;
import com.ms.account.service.feature.customerreference.application.repository.CustomerReferenceRepository;
import com.ms.account.service.feature.customerreference.domain.model.CustomerReference;
import com.ms.account.service.feature.report.application.dto.AccountReportResult;
import com.ms.account.service.feature.report.application.dto.AccountStatementResult;
import com.ms.account.service.feature.report.application.dto.TransactionReportResult;
import com.ms.account.service.feature.report.domain.model.DateRange;
import com.ms.account.service.feature.transaction.application.repository.TransactionRepository;
import com.ms.account.service.feature.transaction.domain.enums.TransactionType;
import com.ms.account.service.feature.transaction.domain.model.Transaction;
import com.ms.account.service.shared.application.exception.ResourceNotFoundException;

import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
public class GenerateAccountStatementUseCase {

    private final CustomerReferenceRepository customerReferenceRepository;
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    public AccountStatementResult execute(
            UUID customerId,
            DateRange dateRange
    ) {

        CustomerReference customer = customerReferenceRepository
                .findById(customerId)
                .orElseThrow(
                        () -> new ResourceNotFoundException(
                                "No se encontró el cliente: " + customerId
                        )
                );

        List<AccountReportResult> accounts = accountRepository
                .findAllByCustomerId(customerId)
                .stream()
                .map(account -> generateAccountReport(
                        account,
                        dateRange
                ))
                .toList();

        return new AccountStatementResult(
                customer.customerId(),
                customer.name(),
                customer.active(),
                dateRange.startDate(),
                dateRange.endDate(),
                accounts
        );
    }

    private AccountReportResult generateAccountReport(
            Account account,
            DateRange dateRange
    ) {

        List<Transaction> transactions = transactionRepository
                .findAllByAccountId(account.getId());

        Instant start = dateRange.startInstant();
        Instant end = dateRange.endExclusiveInstant();

        BigDecimal openingBalance = account.getInitialBalance();

        BigDecimal totalDeposits = new BigDecimal("0.00");
        BigDecimal totalWithdrawals = new BigDecimal("0.00");

        List<TransactionReportResult> periodTransactions =
                new ArrayList<>();

        for (Transaction transaction : transactions) {

            Instant date = transaction.getDate();

            if (date.isBefore(start)) {

                openingBalance = openingBalance.add(
                        transaction.getAmount()
                );

                continue;
            }

            if (!date.isBefore(end)) {
                continue;
            }

            if (transaction.getTransactionType()
                    == TransactionType.DEPOSIT) {

                totalDeposits = totalDeposits.add(
                        transaction.getAmount()
                );

            } else {

                totalWithdrawals = totalWithdrawals.add(
                        transaction.getAmount().abs()
                );
            }

            periodTransactions.add(
                    TransactionReportResult.from(transaction)
            );
        }

        BigDecimal closingBalance = openingBalance
                .add(totalDeposits)
                .subtract(totalWithdrawals);

        return new AccountReportResult(
                account.getId(),
                account.getAccountNumber(),
                account.getAccountType(),
                account.isActive(),
                account.getInitialBalance(),
                openingBalance,
                closingBalance,
                account.getAvailableBalance(),
                totalDeposits,
                totalWithdrawals,
                periodTransactions
        );
    }
}
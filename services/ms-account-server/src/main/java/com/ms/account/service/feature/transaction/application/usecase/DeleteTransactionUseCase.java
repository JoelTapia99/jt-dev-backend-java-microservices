package com.ms.account.service.feature.transaction.application.usecase;

import com.ms.account.service.feature.account.application.exception.AccountNotFoundException;
import com.ms.account.service.feature.account.application.repository.AccountRepository;
import com.ms.account.service.feature.account.domain.model.Account;
import com.ms.account.service.feature.transaction.application.exception.TransactionNotFoundException;
import com.ms.account.service.feature.transaction.application.repository.TransactionRepository;
import com.ms.account.service.feature.transaction.domain.model.Transaction;
import lombok.RequiredArgsConstructor;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
public class DeleteTransactionUseCase {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final RecalculateBalanceUseCase recalculateBalanceUseCase;

    public void execute(UUID id) {

        UUID accountId = transactionRepository
                .findAccountIdById(id)
                .orElseThrow(
                        () -> new TransactionNotFoundException(id)
                );

        Account account = accountRepository
                .findByIdForUpdate(accountId)
                .orElseThrow(
                        () -> new AccountNotFoundException(accountId)
                );

        List<Transaction> transactions = new ArrayList<>(
                transactionRepository.findAllByAccountId(accountId)
        );

        Transaction transaction = transactions.stream()
                .filter(item -> item.getId().equals(id))
                .findFirst()
                .orElseThrow(
                        () -> new TransactionNotFoundException(id)
                );

        transactions.remove(transaction);

        recalculateBalanceUseCase.execute(
                account,
                transactions
        );

        transactionRepository.delete(transaction);
    }
}
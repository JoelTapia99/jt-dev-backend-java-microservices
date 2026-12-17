package com.ms.account.service.feature.transaction.application.usecase;

import com.ms.account.service.feature.account.application.exception.AccountNotFoundException;
import com.ms.account.service.feature.account.application.repository.AccountRepository;
import com.ms.account.service.feature.account.domain.model.Account;
import com.ms.account.service.feature.transaction.application.dto.PatchTransactionCommand;
import com.ms.account.service.feature.transaction.application.dto.TransactionResult;
import com.ms.account.service.feature.transaction.application.dto.UpdateTransactionCommand;
import com.ms.account.service.feature.transaction.application.exception.TransactionNotFoundException;
import com.ms.account.service.feature.transaction.application.repository.TransactionRepository;
import com.ms.account.service.feature.transaction.domain.model.Transaction;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

@RequiredArgsConstructor
public class UpdateTransactionUseCase {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final RecalculateBalanceUseCase recalculateBalanceUseCase;

    public TransactionResult execute(
            UUID id,
            UpdateTransactionCommand command
    ) {
        Account account = lockAccount(id);

        List<Transaction> transactions =
                transactionRepository.findAllByAccountId(
                        account.getId()
                );

        Transaction transaction = findTransaction(
                id,
                transactions
        );

        return update(
                account,
                transaction,
                transactions,
                command
        );
    }

    public TransactionResult executePartial(
            UUID id,
            PatchTransactionCommand command
    ) {
        Account account = lockAccount(id);

        List<Transaction> transactions =
                transactionRepository.findAllByAccountId(
                        account.getId()
                );

        Transaction transaction = findTransaction(
                id,
                transactions
        );

        UpdateTransactionCommand updateCommand =
                new UpdateTransactionCommand(
                        Objects.requireNonNullElse(
                                command.transactionType(),
                                transaction.getTransactionType()
                        ),
                        Objects.requireNonNullElse(
                                command.amount(),
                                transaction.getAmount()
                        )
                );

        return update(
                account,
                transaction,
                transactions,
                updateCommand
        );
    }

    private TransactionResult update(
            Account account,
            Transaction transaction,
            List<Transaction> transactions,
            UpdateTransactionCommand command
    ) {
        transaction.update(
                command.transactionType(),
                command.amount()
        );

        recalculateBalanceUseCase.execute(
                account,
                transactions
        );

        return TransactionResult.from(transaction);
    }

    private Account lockAccount(UUID transactionId) {

        UUID accountId = transactionRepository
                .findAccountIdById(transactionId)
                .orElseThrow(
                        () -> new TransactionNotFoundException(
                                transactionId
                        )
                );

        return accountRepository.findByIdForUpdate(accountId)
                .orElseThrow(
                        () -> new AccountNotFoundException(accountId)
                );
    }

    private Transaction findTransaction(
            UUID id,
            List<Transaction> transactions
    ) {
        return transactions.stream()
                .filter(transaction ->
                        transaction.getId().equals(id)
                )
                .findFirst()
                .orElseThrow(
                        () -> new TransactionNotFoundException(id)
                );
    }
}
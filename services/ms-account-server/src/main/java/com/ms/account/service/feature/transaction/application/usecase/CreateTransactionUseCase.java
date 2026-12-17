package com.ms.account.service.feature.transaction.application.usecase;

import com.ms.account.service.feature.account.application.exception.AccountNotFoundException;
import com.ms.account.service.feature.account.application.repository.AccountRepository;
import com.ms.account.service.feature.account.domain.model.Account;
import com.ms.account.service.feature.transaction.application.dto.CreateTransactionCommand;
import com.ms.account.service.feature.transaction.application.dto.TransactionResult;
import com.ms.account.service.feature.transaction.application.repository.TransactionRepository;
import com.ms.account.service.feature.transaction.domain.model.Transaction;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CreateTransactionUseCase {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    public TransactionResult execute(
            CreateTransactionCommand command
    ) {
        Account account = accountRepository
                .findByIdForUpdate(command.accountId())
                .orElseThrow(
                        () -> new AccountNotFoundException(
                                command.accountId()
                        )
                );

        long sequence = Math.addExact(
                transactionRepository.findLastSequence(
                        account.getId()
                ),
                1L
        );

        Transaction transaction = Transaction.create(
                account.getId(),
                command.transactionType(),
                command.amount(),
                account.getAvailableBalance(),
                sequence
        );

        switch (transaction.getTransactionType()) {
            case DEPOSIT ->
                    account.deposit(transaction.getAmount());

            case WITHDRAWAL ->
                    account.withdraw(transaction.getAmount().abs());
        }

        transaction.updateBalance(
                account.getAvailableBalance()
        );

        accountRepository.save(account);

        Transaction savedTransaction =
                transactionRepository.save(transaction);

        return TransactionResult.from(savedTransaction);
    }
}
package com.ms.account.service.feature.transaction.application.usecase;

import com.ms.account.service.feature.account.application.repository.AccountRepository;
import com.ms.account.service.feature.account.domain.exception.InvalidAccountException;
import com.ms.account.service.feature.account.domain.model.Account;
import com.ms.account.service.feature.transaction.application.repository.TransactionRepository;
import com.ms.account.service.feature.transaction.domain.model.Transaction;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
public class RecalculateBalanceUseCase {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    public void execute(
            Account account,
            List<Transaction> transactions
    ) {
        if (!account.isActive()) {
            throw new InvalidAccountException(
                    "La cuenta se encuentra inactiva"
            );
        }

        Account recalculatedAccount = Account.restore(
                account.getId(),
                account.getCustomerId(),
                account.getAccountNumber(),
                account.getAccountType(),
                account.getInitialBalance(),
                account.getInitialBalance(),
                account.isActive(),
                account.getVersion()
        );

        for (Transaction transaction : transactions) {

            applyTransaction(recalculatedAccount, transaction);

            transaction.updateBalance(
                    recalculatedAccount.getAvailableBalance()
            );
        }

        accountRepository.save(recalculatedAccount);

        transactionRepository.saveAll(transactions);
    }

    private void applyTransaction(
            Account account,
            Transaction transaction
    ) {
        switch (transaction.getTransactionType()) {
            case DEPOSIT -> account.deposit(transaction.getAmount());

            case WITHDRAWAL -> account.withdraw(transaction.getAmount().abs());
        }
    }
}
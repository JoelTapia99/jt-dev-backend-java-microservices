package com.ms.account.service.feature.transaction.infrastructure.config;

import com.ms.account.service.feature.account.application.repository.AccountRepository;
import com.ms.account.service.feature.transaction.application.repository.TransactionRepository;
import com.ms.account.service.feature.transaction.application.service.TransactionService;
import com.ms.account.service.feature.transaction.application.usecase.CreateTransactionUseCase;
import com.ms.account.service.feature.transaction.application.usecase.DeleteTransactionUseCase;
import com.ms.account.service.feature.transaction.application.usecase.RecalculateBalanceUseCase;
import com.ms.account.service.feature.transaction.application.usecase.UpdateTransactionUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TransactionBeanConfig {

    @Bean
    public RecalculateBalanceUseCase recalculateBalanceUseCase(
            AccountRepository accountRepository,
            TransactionRepository transactionRepository
    ) {
        return new RecalculateBalanceUseCase(
                accountRepository,
                transactionRepository
        );
    }

    @Bean
    public CreateTransactionUseCase createTransactionUseCase(
            AccountRepository accountRepository,
            TransactionRepository transactionRepository
    ) {
        return new CreateTransactionUseCase(
                accountRepository,
                transactionRepository
        );
    }

    @Bean
    public UpdateTransactionUseCase updateTransactionUseCase(
            AccountRepository accountRepository,
            TransactionRepository transactionRepository,
            RecalculateBalanceUseCase recalculateBalanceUseCase
    ) {
        return new UpdateTransactionUseCase(
                accountRepository,
                transactionRepository,
                recalculateBalanceUseCase
        );
    }

    @Bean
    public DeleteTransactionUseCase deleteTransactionUseCase(
            AccountRepository accountRepository,
            TransactionRepository transactionRepository,
            RecalculateBalanceUseCase recalculateBalanceUseCase
    ) {
        return new DeleteTransactionUseCase(
                accountRepository,
                transactionRepository,
                recalculateBalanceUseCase
        );
    }

    @Bean
    public TransactionService transactionService(
            TransactionRepository transactionRepository,
            CreateTransactionUseCase createTransactionUseCase,
            UpdateTransactionUseCase updateTransactionUseCase,
            DeleteTransactionUseCase deleteTransactionUseCase
    ) {
        return new TransactionService(
                transactionRepository,
                createTransactionUseCase,
                updateTransactionUseCase,
                deleteTransactionUseCase
        );
    }
}
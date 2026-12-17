package com.ms.account.service.feature.transaction.application.service;

import com.ms.account.service.feature.transaction.application.dto.CreateTransactionCommand;
import com.ms.account.service.feature.transaction.application.dto.PatchTransactionCommand;
import com.ms.account.service.feature.transaction.application.dto.TransactionResult;
import com.ms.account.service.feature.transaction.application.dto.UpdateTransactionCommand;
import com.ms.account.service.feature.transaction.application.exception.TransactionNotFoundException;
import com.ms.account.service.feature.transaction.application.repository.TransactionRepository;
import com.ms.account.service.feature.transaction.application.usecase.CreateTransactionUseCase;
import com.ms.account.service.feature.transaction.application.usecase.DeleteTransactionUseCase;
import com.ms.account.service.feature.transaction.application.usecase.UpdateTransactionUseCase;
import com.ms.account.service.feature.transaction.domain.model.Transaction;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final CreateTransactionUseCase createTransactionUseCase;
    private final UpdateTransactionUseCase updateTransactionUseCase;
    private final DeleteTransactionUseCase deleteTransactionUseCase;

    @Transactional
    public TransactionResult create(
            CreateTransactionCommand command
    ) {
        return createTransactionUseCase.execute(command);
    }

    @Transactional
    public TransactionResult update(
            UUID id,
            UpdateTransactionCommand command
    ) {
        return updateTransactionUseCase.execute(id, command);
    }

    @Transactional
    public TransactionResult patch(
            UUID id,
            PatchTransactionCommand command
    ) {
        return updateTransactionUseCase.executePartial(id, command);
    }

    public TransactionResult findById(UUID id) {

        return transactionRepository.findById(id)
                .map(TransactionResult::from)
                .orElseThrow(
                        () -> new TransactionNotFoundException(id)
                );
    }

    public List<TransactionResult> findAll(UUID accountId) {

        List<Transaction> transactions = accountId == null
                ? transactionRepository.findAll()
                : transactionRepository.findAllByAccountId(accountId);

        return transactions.stream()
                .map(TransactionResult::from)
                .toList();
    }

    @Transactional
    public void delete(UUID id) {
        deleteTransactionUseCase.execute(id);
    }
}
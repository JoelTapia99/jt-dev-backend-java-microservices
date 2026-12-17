package com.ms.account.service.feature.transaction.application.repository;

import com.ms.account.service.feature.transaction.domain.model.Transaction;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TransactionRepository {

    Transaction save(Transaction transaction);

    void saveAll(List<Transaction> transactions);

    Optional<Transaction> findById(UUID id);

    Optional<UUID> findAccountIdById(UUID id);

    List<Transaction> findAll();

    List<Transaction> findAllByAccountId(UUID accountId);

    long findLastSequence(UUID accountId);

    void delete(Transaction transaction);
}
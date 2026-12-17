package com.ms.account.service.feature.transaction.infrastructure.persistence.mapper;

import com.ms.account.service.feature.transaction.domain.model.Transaction;
import com.ms.account.service.feature.transaction.infrastructure.persistence.entity.TransactionEntity;
import org.springframework.stereotype.Component;

@Component
public class TransactionPersistenceMapper {

    public TransactionEntity toEntity(Transaction transaction) {

        TransactionEntity entity = new TransactionEntity();

        entity.setId(transaction.getId());
        entity.setAccountId(transaction.getAccountId());
        entity.setDate(transaction.getDate());
        entity.setTransactionType(transaction.getTransactionType());
        entity.setAmount(transaction.getAmount());
        entity.setBalance(transaction.getBalance());
        entity.setSequence(transaction.getSequence());

        return entity;
    }

    public Transaction toDomain(TransactionEntity entity) {

        return Transaction.restore(
                entity.getId(),
                entity.getAccountId(),
                entity.getDate(),
                entity.getTransactionType(),
                entity.getAmount(),
                entity.getBalance(),
                entity.getSequence()
        );
    }
}
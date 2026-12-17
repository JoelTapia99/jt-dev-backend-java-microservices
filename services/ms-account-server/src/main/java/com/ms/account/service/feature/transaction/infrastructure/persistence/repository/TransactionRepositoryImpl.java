package com.ms.account.service.feature.transaction.infrastructure.persistence.repository;

import com.ms.account.service.feature.transaction.application.repository.TransactionRepository;
import com.ms.account.service.feature.transaction.domain.model.Transaction;
import com.ms.account.service.feature.transaction.infrastructure.persistence.entity.TransactionEntity;
import com.ms.account.service.feature.transaction.infrastructure.persistence.mapper.TransactionPersistenceMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class TransactionRepositoryImpl
        implements TransactionRepository {

    private final TransactionJpaRepository jpaRepository;
    private final TransactionPersistenceMapper mapper;

    @Override
    public Transaction save(Transaction transaction) {

        TransactionEntity entity = mapper.toEntity(transaction);

        return mapper.toDomain(
                jpaRepository.save(entity)
        );
    }

    @Override
    public void saveAll(List<Transaction> transactions) {

        List<TransactionEntity> entities = transactions.stream()
                .map(mapper::toEntity)
                .toList();

        jpaRepository.saveAll(entities);
    }

    @Override
    public Optional<Transaction> findById(UUID id) {

        return jpaRepository.findById(id)
                .map(mapper::toDomain);
    }

    @Override
    public Optional<UUID> findAccountIdById(UUID id) {

        return jpaRepository.findAccountIdById(id);
    }

    @Override
    public List<Transaction> findAll() {

        return jpaRepository.findAllByOrderByDateDescIdAsc()
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<Transaction> findAllByAccountId(UUID accountId) {

        return jpaRepository
                .findAllByAccountIdOrderBySequenceAsc(accountId)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public long findLastSequence(UUID accountId) {

        return jpaRepository.findLastSequence(accountId);
    }

    @Override
    public void delete(Transaction transaction) {

        jpaRepository.deleteById(transaction.getId());
    }
}
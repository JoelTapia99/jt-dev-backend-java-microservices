package com.ms.account.service.feature.transaction.infrastructure.persistence.repository;

import com.ms.account.service.feature.transaction.infrastructure.persistence.entity.TransactionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TransactionJpaRepository
        extends JpaRepository<TransactionEntity, UUID> {

    List<TransactionEntity> findAllByAccountIdOrderBySequenceAsc(
            UUID accountId
    );

    List<TransactionEntity> findAllByOrderByDateDescIdAsc();

    @Query("""
            SELECT t.accountId
            FROM TransactionEntity t
            WHERE t.id = :id
            """)
    Optional<UUID> findAccountIdById(
            @Param("id") UUID id
    );

    @Query("""
            SELECT COALESCE(MAX(t.sequence), 0)
            FROM TransactionEntity t
            WHERE t.accountId = :accountId
            """)
    long findLastSequence(
            @Param("accountId") UUID accountId
    );
}
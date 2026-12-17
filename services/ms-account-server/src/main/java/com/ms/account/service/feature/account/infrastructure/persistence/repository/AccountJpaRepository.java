package com.ms.account.service.feature.account.infrastructure.persistence.repository;

import com.ms.account.service.feature.account.infrastructure.persistence.entity.AccountEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AccountJpaRepository
        extends JpaRepository<AccountEntity, UUID> {

    List<AccountEntity> findAllByCustomerId(UUID customerId);

    boolean existsByAccountNumber(String accountNumber);
}
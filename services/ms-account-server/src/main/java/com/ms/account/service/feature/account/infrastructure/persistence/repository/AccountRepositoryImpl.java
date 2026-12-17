package com.ms.account.service.feature.account.infrastructure.persistence.repository;

import com.ms.account.service.feature.account.application.exception.AccountNotFoundException;
import com.ms.account.service.feature.account.application.repository.AccountRepository;
import com.ms.account.service.feature.account.domain.model.Account;
import com.ms.account.service.feature.account.infrastructure.persistence.entity.AccountEntity;
import com.ms.account.service.feature.account.infrastructure.persistence.mapper.AccountPersistenceMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class AccountRepositoryImpl implements AccountRepository {

    private final AccountJpaRepository jpaRepository;
    private final AccountPersistenceMapper mapper;

    @Override
    public Account save(Account account) {

        AccountEntity entity = mapper.toEntity(account);

        AccountEntity savedEntity = jpaRepository.save(entity);

        return mapper.toDomain(savedEntity);
    }

    @Override
    public Optional<Account> findById(UUID id) {

        return jpaRepository.findById(id)
                .map(mapper::toDomain);
    }

    @Override
    public List<Account> findAll() {

        return jpaRepository.findAll()
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public List<Account> findAllByCustomerId(UUID customerId) {

        return jpaRepository.findAllByCustomerId(customerId)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public boolean existsByAccountNumber(String accountNumber) {

        return jpaRepository.existsByAccountNumber(accountNumber);
    }

    @Override
    public void delete(Account account) {

        AccountEntity entity = jpaRepository.findById(account.getId())
                .orElseThrow(
                        () -> new AccountNotFoundException(account.getId())
                );

        if (!Objects.equals(
                entity.getVersion(),
                account.getVersion()
        )) {
            throw new ObjectOptimisticLockingFailureException(
                    AccountEntity.class,
                    account.getId()
            );
        }

        jpaRepository.delete(entity);
    }

    @Override
    public Optional<Account> findByIdForUpdate(UUID id) {
        return jpaRepository.findByIdForUpdate(id)
                .map(mapper::toDomain);
    }
}
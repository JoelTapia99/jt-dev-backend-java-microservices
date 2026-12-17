package com.ms.account.service.feature.account.application.repository;

import com.ms.account.service.feature.account.domain.model.Account;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AccountRepository {

    Account save(Account account);

    Optional<Account> findById(UUID id);

    List<Account> findAll();

    List<Account> findAllByCustomerId(UUID customerId);

    boolean existsByAccountNumber(String accountNumber);

    void delete(Account account);

    Optional<Account> findByIdForUpdate(UUID id);
}
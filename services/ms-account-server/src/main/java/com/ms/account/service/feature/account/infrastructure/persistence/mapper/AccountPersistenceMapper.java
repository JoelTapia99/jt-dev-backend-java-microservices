package com.ms.account.service.feature.account.infrastructure.persistence.mapper;

import com.ms.account.service.feature.account.domain.model.Account;
import com.ms.account.service.feature.account.infrastructure.persistence.entity.AccountEntity;
import org.springframework.stereotype.Component;

@Component
public class AccountPersistenceMapper {

    public AccountEntity toEntity(Account account) {

        AccountEntity entity = new AccountEntity();

        entity.setId(account.getId());
        entity.setCustomerId(account.getCustomerId());
        entity.setAccountNumber(account.getAccountNumber());
        entity.setAccountType(account.getAccountType());
        entity.setInitialBalance(account.getInitialBalance());
        entity.setAvailableBalance(account.getAvailableBalance());
        entity.setActive(account.isActive());
        entity.setVersion(account.getVersion());

        return entity;
    }

    public Account toDomain(AccountEntity entity) {

        return Account.restore(
                entity.getId(),
                entity.getCustomerId(),
                entity.getAccountNumber(),
                entity.getAccountType(),
                entity.getInitialBalance(),
                entity.getAvailableBalance(),
                entity.isActive(),
                entity.getVersion()
        );
    }
}
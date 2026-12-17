package com.ms.account.service.feature.account.application.usecase;

import com.ms.account.service.feature.account.application.dto.AccountResult;
import com.ms.account.service.feature.account.application.dto.CreateAccountCommand;
import com.ms.account.service.feature.account.application.exception.AccountAlreadyExistsException;
import com.ms.account.service.feature.account.application.repository.AccountRepository;
import com.ms.account.service.feature.account.domain.model.Account;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CreateAccountUseCase {

    private final AccountRepository accountRepository;

    public AccountResult execute(CreateAccountCommand command) {

        Account account = Account.create(
                command.customerId(),
                command.accountNumber(),
                command.accountType(),
                command.initialBalance(),
                command.active()
        );

        if (accountRepository.existsByAccountNumber(
                account.getAccountNumber()
        )) {
            throw new AccountAlreadyExistsException(
                    account.getAccountNumber()
            );
        }

        return AccountResult.from(
                accountRepository.save(account)
        );
    }
}
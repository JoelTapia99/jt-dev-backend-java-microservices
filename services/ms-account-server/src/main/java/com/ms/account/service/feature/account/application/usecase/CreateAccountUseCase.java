package com.ms.account.service.feature.account.application.usecase;

import com.ms.account.service.feature.account.application.dto.AccountResult;
import com.ms.account.service.feature.account.application.dto.CreateAccountCommand;
import com.ms.account.service.feature.account.application.exception.AccountAlreadyExistsException;
import com.ms.account.service.feature.account.application.exception.CustomerReferenceNotFoundException;
import com.ms.account.service.feature.account.application.repository.AccountRepository;
import com.ms.account.service.feature.account.domain.exception.InvalidAccountException;
import com.ms.account.service.feature.account.domain.model.Account;

import com.ms.account.service.feature.customerreference.application.repository.CustomerReferenceRepository;
import com.ms.account.service.feature.customerreference.domain.model.CustomerReference;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CreateAccountUseCase {

    private final AccountRepository accountRepository;
    private final CustomerReferenceRepository customerReferenceRepository;

    public AccountResult execute(CreateAccountCommand command) {

        CustomerReference customer = customerReferenceRepository
                .findById(command.customerId())
                .orElseThrow(
                        () -> new CustomerReferenceNotFoundException(
                                command.customerId()
                        )
                );

        if (!customer.active()) {
            throw new InvalidAccountException(
                    "El cliente se encuentra inactivo"
            );
        }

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
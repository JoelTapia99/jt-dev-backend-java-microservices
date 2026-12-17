package com.ms.account.service.feature.account.application.service;

import com.ms.account.service.feature.account.application.dto.AccountResult;
import com.ms.account.service.feature.account.application.dto.CreateAccountCommand;
import com.ms.account.service.feature.account.application.dto.PatchAccountCommand;
import com.ms.account.service.feature.account.application.dto.UpdateAccountCommand;
import com.ms.account.service.feature.account.application.exception.AccountDeletionException;
import com.ms.account.service.feature.account.application.exception.AccountNotFoundException;
import com.ms.account.service.feature.account.application.repository.AccountRepository;
import com.ms.account.service.feature.account.application.usecase.CreateAccountUseCase;
import com.ms.account.service.feature.account.application.usecase.UpdateAccountUseCase;
import com.ms.account.service.feature.account.domain.model.Account;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AccountService {

    private final AccountRepository accountRepository;
    private final CreateAccountUseCase createAccountUseCase;
    private final UpdateAccountUseCase updateAccountUseCase;

    @Transactional
    public AccountResult create(CreateAccountCommand command) {
        return createAccountUseCase.execute(command);
    }

    @Transactional
    public AccountResult update(
            UUID id,
            UpdateAccountCommand command
    ) {
        return updateAccountUseCase.execute(id, command);
    }

    @Transactional
    public AccountResult patch(
            UUID id,
            PatchAccountCommand command
    ) {
        return updateAccountUseCase.executePartial(id, command);
    }

    public AccountResult findById(UUID id) {
        return AccountResult.from(findAccount(id));
    }

    public List<AccountResult> findAll(UUID customerId) {

        List<Account> accounts = customerId == null
                ? accountRepository.findAll()
                : accountRepository.findAllByCustomerId(customerId);

        return accounts.stream()
                .map(AccountResult::from)
                .toList();
    }

    @Transactional
    public void delete(UUID id) {

        Account account = accountRepository.findByIdForUpdate(id)
                .orElseThrow(
                        () -> new AccountNotFoundException(id)
                );

        if (account.getAvailableBalance().signum() != 0) {
            throw new AccountDeletionException();
        }

        accountRepository.delete(account);
    }

    private Account findAccount(UUID id) {
        return accountRepository.findById(id)
                .orElseThrow(
                        () -> new AccountNotFoundException(id)
                );
    }
}
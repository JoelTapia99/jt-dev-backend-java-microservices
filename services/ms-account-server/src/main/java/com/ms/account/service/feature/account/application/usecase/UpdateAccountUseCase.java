package com.ms.account.service.feature.account.application.usecase;

import com.ms.account.service.feature.account.application.dto.AccountResult;
import com.ms.account.service.feature.account.application.dto.PatchAccountCommand;
import com.ms.account.service.feature.account.application.dto.UpdateAccountCommand;
import com.ms.account.service.feature.account.application.exception.AccountNotFoundException;
import com.ms.account.service.feature.account.application.repository.AccountRepository;
import com.ms.account.service.feature.account.domain.model.Account;
import lombok.RequiredArgsConstructor;

import java.util.Objects;
import java.util.UUID;

@RequiredArgsConstructor
public class UpdateAccountUseCase {

    private final AccountRepository accountRepository;

    public AccountResult execute(
            UUID id,
            UpdateAccountCommand command
    ) {
        Account account = findAccount(id);

        return update(account, command);
    }

    public AccountResult executePartial(
            UUID id,
            PatchAccountCommand command
    ) {
        Account account = findAccount(id);

        UpdateAccountCommand updateCommand =
                new UpdateAccountCommand(
                        Objects.requireNonNullElse(
                                command.accountType(),
                                account.getAccountType()
                        ),
                        Objects.requireNonNullElse(
                                command.active(),
                                account.isActive()
                        )
                );

        return update(account, updateCommand);
    }

    private Account findAccount(UUID id) {
        return accountRepository.findByIdForUpdate(id)
                .orElseThrow(
                        () -> new AccountNotFoundException(id)
                );
    }

    private AccountResult update(
            Account account,
            UpdateAccountCommand command
    ) {
        account.update(
                command.accountType(),
                command.active()
        );

        return AccountResult.from(
                accountRepository.save(account)
        );
    }
}
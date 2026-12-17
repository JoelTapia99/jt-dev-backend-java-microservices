package com.ms.account.service.feature.account.api.mapper;

import com.ms.account.service.feature.account.api.dto.request.CreateAccountRequest;
import com.ms.account.service.feature.account.api.dto.request.PatchAccountRequest;
import com.ms.account.service.feature.account.api.dto.request.UpdateAccountRequest;
import com.ms.account.service.feature.account.api.dto.response.AccountResponse;
import com.ms.account.service.feature.account.application.dto.AccountResult;
import com.ms.account.service.feature.account.application.dto.CreateAccountCommand;
import com.ms.account.service.feature.account.application.dto.PatchAccountCommand;
import com.ms.account.service.feature.account.application.dto.UpdateAccountCommand;
import org.springframework.stereotype.Component;

@Component
public class AccountApiMapper {

    public CreateAccountCommand toCommand(
            CreateAccountRequest request
    ) {
        return new CreateAccountCommand(
                request.customerId(),
                request.accountNumber(),
                request.accountType(),
                request.initialBalance(),
                request.active()
        );
    }

    public UpdateAccountCommand toCommand(
            UpdateAccountRequest request
    ) {
        return new UpdateAccountCommand(
                request.accountType(),
                request.active()
        );
    }

    public PatchAccountCommand toCommand(
            PatchAccountRequest request
    ) {
        return new PatchAccountCommand(
                request.accountType(),
                request.active()
        );
    }

    public AccountResponse toResponse(AccountResult result) {

        return new AccountResponse(
                result.id(),
                result.customerId(),
                result.accountNumber(),
                result.accountType(),
                result.initialBalance(),
                result.availableBalance(),
                result.active()
        );
    }
}
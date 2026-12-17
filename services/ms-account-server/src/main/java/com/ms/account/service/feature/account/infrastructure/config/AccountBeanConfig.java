package com.ms.account.service.feature.account.infrastructure.config;

import com.ms.account.service.feature.account.application.repository.AccountRepository;
import com.ms.account.service.feature.account.application.service.AccountService;
import com.ms.account.service.feature.account.application.usecase.CreateAccountUseCase;
import com.ms.account.service.feature.account.application.usecase.UpdateAccountUseCase;
import com.ms.account.service.feature.customerreference.application.repository.CustomerReferenceRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AccountBeanConfig {

    @Bean
    public CreateAccountUseCase createAccountUseCase(
            AccountRepository accountRepository,
            CustomerReferenceRepository customerReferenceRepository
    ) {
        return new CreateAccountUseCase(
                accountRepository,
                customerReferenceRepository
        );
    }

    @Bean
    public UpdateAccountUseCase updateAccountUseCase(
            AccountRepository accountRepository
    ) {
        return new UpdateAccountUseCase(accountRepository);
    }

    @Bean
    public AccountService accountService(
            AccountRepository accountRepository,
            CreateAccountUseCase createAccountUseCase,
            UpdateAccountUseCase updateAccountUseCase
    ) {
        return new AccountService(
                accountRepository,
                createAccountUseCase,
                updateAccountUseCase
        );
    }
}
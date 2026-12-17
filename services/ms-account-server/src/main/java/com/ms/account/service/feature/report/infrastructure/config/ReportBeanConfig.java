package com.ms.account.service.feature.report.infrastructure.config;

import com.ms.account.service.feature.account.application.repository.AccountRepository;
import com.ms.account.service.feature.customerreference.application.repository.CustomerReferenceRepository;
import com.ms.account.service.feature.report.application.service.ReportService;
import com.ms.account.service.feature.report.application.usecase.GenerateAccountStatementUseCase;
import com.ms.account.service.feature.transaction.application.repository.TransactionRepository;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ReportBeanConfig {

    @Bean
    public GenerateAccountStatementUseCase generateAccountStatementUseCase(
            CustomerReferenceRepository customerReferenceRepository,
            AccountRepository accountRepository,
            TransactionRepository transactionRepository
    ) {

        return new GenerateAccountStatementUseCase(
                customerReferenceRepository,
                accountRepository,
                transactionRepository
        );
    }

    @Bean
    public ReportService reportService(
            GenerateAccountStatementUseCase generateAccountStatementUseCase
    ) {

        return new ReportService(
                generateAccountStatementUseCase
        );
    }
}
package com.ms.account.service.feature.report.application.service;

import com.ms.account.service.feature.report.application.dto.AccountStatementResult;
import com.ms.account.service.feature.report.application.usecase.GenerateAccountStatementUseCase;
import com.ms.account.service.feature.report.domain.model.DateRange;

import lombok.RequiredArgsConstructor;

import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@RequiredArgsConstructor
@Transactional(
        readOnly = true,
        isolation = Isolation.REPEATABLE_READ
)
public class ReportService {

    private final GenerateAccountStatementUseCase
            generateAccountStatementUseCase;

    public AccountStatementResult generateAccountStatement(
            UUID customerId,
            String dateRange
    ) {

        return generateAccountStatementUseCase.execute(
                customerId,
                DateRange.parse(dateRange)
        );
    }
}
package com.ms.account.service.feature.report.application.dto;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record AccountStatementResult(
        UUID customerId,
        String customerName,
        boolean customerActive,
        LocalDate startDate,
        LocalDate endDate,
        List<AccountReportResult> accounts
) {
}

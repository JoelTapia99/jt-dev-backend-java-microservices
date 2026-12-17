package com.ms.account.service.feature.report.domain.model;

import com.ms.account.service.feature.report.domain.exception.InvalidDateRangeException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class DateRangeTest {

    @Test
    void shouldRejectInvalidDateRange() {

        assertThrows(
                InvalidDateRangeException.class,
                () -> DateRange.parse(
                        "2026-12-17,2026-12-01"
                )
        );
    }
}
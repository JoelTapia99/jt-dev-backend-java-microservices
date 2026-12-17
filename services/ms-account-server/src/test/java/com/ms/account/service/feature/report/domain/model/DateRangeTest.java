package com.ms.account.service.feature.report.domain.model;

import com.ms.account.service.feature.report.domain.exception.InvalidDateRangeException;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.*;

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

    @Test
    void shouldParseValidInclusiveRange() {
        DateRange range = DateRange.parse("2026-12-01,2026-12-17");

        assertTrue(range.contains(Instant.parse("2026-12-01T05:00:00Z")));
        assertTrue(range.contains(Instant.parse("2026-12-17T23:59:59Z")));
        assertFalse(range.contains(Instant.parse("2026-12-18T05:00:00Z")));
    }

    @Test
    void shouldRejectInvalidFormat() {
        assertThrows(InvalidDateRangeException.class,
                () -> DateRange.parse("2026/12/01,2026/12/17"));
        assertThrows(InvalidDateRangeException.class,
                () -> DateRange.parse("2026-12-01"));
    }

    @Test
    void shouldConvertStartAndEndDatesToGuayaquilZone() {
        DateRange range = DateRange.parse("2026-12-01,2026-12-01");

        assertEquals(Instant.parse("2026-12-01T05:00:00Z"), range.startInstant());
        assertEquals(Instant.parse("2026-12-02T05:00:00Z"), range.endExclusiveInstant());
    }
}
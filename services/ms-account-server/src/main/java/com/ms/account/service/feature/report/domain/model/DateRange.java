package com.ms.account.service.feature.report.domain.model;

import com.ms.account.service.feature.report.domain.exception.InvalidDateRangeException;

import java.time.DateTimeException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

public record DateRange(
        LocalDate startDate,
        LocalDate endDate
) {

    private static final ZoneId ZONE_ID =
            ZoneId.of("America/Guayaquil");

    public DateRange {

        if (startDate == null || endDate == null) {
            throw new InvalidDateRangeException(
                    "Las fechas son obligatorias"
            );
        }

        if (startDate.isAfter(endDate)) {
            throw new InvalidDateRangeException(
                    "La fecha inicial no puede ser posterior a la fecha final"
            );
        }

        if (endDate.equals(LocalDate.MAX)) {
            throw new InvalidDateRangeException(
                    "La fecha final supera el rango permitido"
            );
        }
    }

    public static DateRange parse(String value) {

        if (value == null || value.isBlank()) {
            throw new InvalidDateRangeException(
                    "El rango de fechas es obligatorio"
            );
        }

        String[] dates = value.split(",", -1);

        if (dates.length != 2) {
            throw new InvalidDateRangeException(
                    "El formato debe ser yyyy-MM-dd,yyyy-MM-dd"
            );
        }

        try {
            return new DateRange(
                    LocalDate.parse(dates[0].strip()),
                    LocalDate.parse(dates[1].strip())
            );

        } catch (DateTimeException exception) {
            throw new InvalidDateRangeException(
                    "El formato de las fechas no es válido"
            );
        }
    }

    public Instant startInstant() {
        return startDate.atStartOfDay(ZONE_ID)
                .toInstant();
    }

    public Instant endExclusiveInstant() {
        return endDate.plusDays(1)
                .atStartOfDay(ZONE_ID)
                .toInstant();
    }

    public boolean contains(Instant instant) {
        return !instant.isBefore(startInstant())
                && instant.isBefore(endExclusiveInstant());
    }
}
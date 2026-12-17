package com.ms.account.service.feature.report.domain.exception;

import com.ms.account.service.shared.domain.exception.DomainException;

public class InvalidDateRangeException extends DomainException {

    public InvalidDateRangeException(String message) {
        super(message);
    }
}
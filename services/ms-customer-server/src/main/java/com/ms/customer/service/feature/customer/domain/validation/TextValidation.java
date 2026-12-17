package com.ms.customer.service.feature.customer.domain.validation;

import com.ms.customer.service.feature.customer.domain.exception.InvalidCustomerException;

public final class TextValidation {
    public static void isRequired(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new InvalidCustomerException(field + " es obligatorio");
        }
    }

    public static void requiredAndMaxLength(String value, String field, int maxLength) {
        isRequired(value, field);

        if (value.strip().length() > maxLength) {
            throw new InvalidCustomerException(field + " supera la longitud permitida");
        }
    }


}

package com.ms.customer.service.feature.customer.application.validations;

public class ClazzValidator {
    public static <T> T valueOrDefault(T value, T defaultValue) {
        return value != null ? value : defaultValue;
    }
}

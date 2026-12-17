package com.ms.customer.service.feature.customer.application.dto;

import com.ms.customer.service.feature.customer.domain.enums.Gender;

public record CreateCustomerCommand(
        String name,
        Gender gender,
        Integer age,
        String identification,
        String address,
        String phone,
        String password,
        boolean active
) {
}
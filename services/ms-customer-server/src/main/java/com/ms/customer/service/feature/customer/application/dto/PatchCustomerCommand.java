package com.ms.customer.service.feature.customer.application.dto;

import com.ms.customer.service.feature.customer.domain.enums.Gender;

public record PatchCustomerCommand(
        String name,
        Gender gender,
        Integer age,
        String identification,
        String address,
        String phone,
        String password,
        Boolean active
) {
}
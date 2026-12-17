package com.ms.customer.service.feature.customer.api.dto.response;

import com.ms.customer.service.feature.customer.domain.enums.Gender;

import java.util.UUID;

public record CustomerResponse(
        UUID customerId,
        String name,
        Gender gender,
        Integer age,
        String identification,
        String address,
        String phone,
        boolean active
) {
}
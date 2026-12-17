package com.ms.account.service.feature.customerreference.application.dto;

import java.util.UUID;

public record CustomerEvent(
        UUID customerId,
        String name,
        boolean active
) {
}
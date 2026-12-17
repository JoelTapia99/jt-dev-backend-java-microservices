package com.ms.account.service.feature.customerreference.domain.model;

import java.util.UUID;

public record CustomerReference(
        UUID customerId,
        String name,
        boolean active
) {
}
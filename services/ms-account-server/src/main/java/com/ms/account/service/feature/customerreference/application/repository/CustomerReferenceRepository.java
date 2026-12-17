package com.ms.account.service.feature.customerreference.application.repository;

import com.ms.account.service.feature.customerreference.domain.model.CustomerReference;

import java.util.Optional;
import java.util.UUID;

public interface CustomerReferenceRepository {

    void save(CustomerReference customer);

    Optional<CustomerReference> findById(UUID customerId);
}
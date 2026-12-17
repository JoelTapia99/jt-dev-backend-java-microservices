package com.ms.customer.service.feature.customer.infrastructure.persistence.repository;

import com.ms.customer.service.feature.customer.infrastructure.persistence.entity.CustomerEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface CustomerJpaRepository
        extends JpaRepository<CustomerEntity, UUID> {

    Optional<CustomerEntity> findByCustomerId(UUID customerId);

    boolean existsByIdentification(String identification);

    boolean existsByIdentificationAndCustomerIdNot(
            String identification,
            UUID customerId
    );
}
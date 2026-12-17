package com.ms.account.service.feature.customerreference.infrastructure.persistence.repository;

import com.ms.account.service.feature.customerreference.application.repository.CustomerReferenceRepository;
import com.ms.account.service.feature.customerreference.domain.model.CustomerReference;
import com.ms.account.service.feature.customerreference.infrastructure.persistence.entity.CustomerReferenceEntity;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class CustomerReferenceRepositoryImpl
        implements CustomerReferenceRepository {

    private final CustomerReferenceJpaRepository jpaRepository;

    @Override
    public void save(CustomerReference customer) {

        CustomerReferenceEntity entity =
                new CustomerReferenceEntity();

        entity.setCustomerId(customer.customerId());
        entity.setName(customer.name());
        entity.setActive(customer.active());

        jpaRepository.save(entity);
    }

    @Override
    public Optional<CustomerReference> findById(UUID customerId) {

        return jpaRepository.findById(customerId)
                .map(entity -> new CustomerReference(
                        entity.getCustomerId(),
                        entity.getName(),
                        entity.isActive()
                ));
    }
}
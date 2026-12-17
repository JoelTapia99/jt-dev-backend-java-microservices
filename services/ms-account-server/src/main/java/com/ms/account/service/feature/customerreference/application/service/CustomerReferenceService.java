package com.ms.account.service.feature.customerreference.application.service;

import com.ms.account.service.feature.customerreference.application.dto.CustomerEvent;
import com.ms.account.service.feature.customerreference.application.repository.CustomerReferenceRepository;
import com.ms.account.service.feature.customerreference.domain.model.CustomerReference;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CustomerReferenceService {

    private final CustomerReferenceRepository repository;

    @Transactional
    public void synchronize(CustomerEvent event) {

        repository.save(
                new CustomerReference(
                        event.customerId(),
                        event.name(),
                        event.active()
                )
        );
    }

    @Transactional
    public void deactivate(CustomerEvent event) {

        repository.save(
                new CustomerReference(
                        event.customerId(),
                        event.name(),
                        false
                )
        );
    }
}
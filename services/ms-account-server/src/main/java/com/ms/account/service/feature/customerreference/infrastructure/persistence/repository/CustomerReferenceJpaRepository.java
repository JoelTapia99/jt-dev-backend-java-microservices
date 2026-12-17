package com.ms.account.service.feature.customerreference.infrastructure.persistence.repository;

import com.ms.account.service.feature.customerreference.infrastructure.persistence.entity.CustomerReferenceEntity;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface CustomerReferenceJpaRepository
        extends JpaRepository<CustomerReferenceEntity, UUID> {
}
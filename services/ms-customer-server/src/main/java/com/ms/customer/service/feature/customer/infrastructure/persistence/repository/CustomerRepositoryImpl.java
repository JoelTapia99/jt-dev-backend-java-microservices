package com.ms.customer.service.feature.customer.infrastructure.persistence.repository;

import com.ms.customer.service.feature.customer.application.repository.CustomerRepository;
import com.ms.customer.service.feature.customer.domain.model.Customer;
import com.ms.customer.service.feature.customer.infrastructure.persistence.entity.CustomerEntity;
import com.ms.customer.service.feature.customer.infrastructure.persistence.mapper.CustomerPersistenceMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class CustomerRepositoryImpl implements CustomerRepository {

    private final CustomerJpaRepository jpaRepository;
    private final CustomerPersistenceMapper mapper;

    @Override
    public Customer save(Customer customer) {

        CustomerEntity entity = mapper.toEntity(customer);

        CustomerEntity savedEntity = jpaRepository.saveAndFlush(entity);

        return mapper.toDomain(savedEntity);
    }

    @Override
    public Optional<Customer> findByCustomerId(UUID customerId) {

        return jpaRepository.findByCustomerId(customerId)
                .map(mapper::toDomain);
    }

    @Override
    public List<Customer> findAll() {

        return jpaRepository.findAll()
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public boolean existsByIdentification(String identification) {

        return jpaRepository.existsByIdentification(identification);
    }

    @Override
    public boolean existsByIdentificationAndCustomerIdNot(
            String identification,
            UUID customerId
    ) {
        return jpaRepository
                .existsByIdentificationAndCustomerIdNot(
                        identification,
                        customerId
                );
    }

    @Override
    public void delete(Customer customer) {

        jpaRepository.deleteById(customer.getId());
    }
}
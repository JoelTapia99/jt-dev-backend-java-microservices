package com.ms.customer.service.feature.customer.application.repository;

import com.ms.customer.service.feature.customer.domain.model.Customer;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CustomerRepository {

    Customer save(Customer customer);

    Optional<Customer> findByCustomerId(UUID customerId);

    List<Customer> findAll();

    boolean existsByIdentification(String identification);

    boolean existsByIdentificationAndCustomerIdNot(
            String identification,
            UUID customerId
    );

    void delete(Customer customer);
}
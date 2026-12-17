package com.ms.customer.service.feature.customer.application.service;

import com.ms.customer.service.feature.customer.application.dto.CreateCustomerCommand;
import com.ms.customer.service.feature.customer.application.dto.CustomerResult;
import com.ms.customer.service.feature.customer.application.dto.PatchCustomerCommand;
import com.ms.customer.service.feature.customer.application.dto.UpdateCustomerCommand;
import com.ms.customer.service.feature.customer.application.exception.CustomerNotFoundException;
import com.ms.customer.service.feature.customer.application.repository.CustomerRepository;
import com.ms.customer.service.feature.customer.application.usecase.CreateCustomerUseCase;
import com.ms.customer.service.feature.customer.application.usecase.UpdateCustomerUseCase;
import com.ms.customer.service.feature.customer.domain.model.Customer;

import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final CreateCustomerUseCase createCustomerUseCase;
    private final UpdateCustomerUseCase updateCustomerUseCase;

    @Transactional
    public CustomerResult create(CreateCustomerCommand command) {
        return createCustomerUseCase.execute(command);
    }

    @Transactional
    public CustomerResult update(
            UUID customerId,
            UpdateCustomerCommand command
    ) {
        return updateCustomerUseCase.execute(customerId, command);
    }

    @Transactional
    public CustomerResult patch(
            UUID customerId,
            PatchCustomerCommand command
    ) {
        return updateCustomerUseCase.executePartial(customerId, command);
    }

    public CustomerResult findById(UUID customerId) {
        return CustomerResult.from(findCustomer(customerId));
    }

    public List<CustomerResult> findAll() {
        return customerRepository.findAll()
                .stream()
                .map(CustomerResult::from)
                .toList();
    }

    @Transactional
    public void delete(UUID customerId) {
        Customer customer = findCustomer(customerId);

        customerRepository.delete(customer);
    }

    private Customer findCustomer(UUID customerId) {
        return customerRepository.findByCustomerId(customerId)
                .orElseThrow(
                        () -> new CustomerNotFoundException(customerId)
                );
    }
}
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

import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final CreateCustomerUseCase createCustomerUseCase;
    private final UpdateCustomerUseCase updateCustomerUseCase;

    public CustomerResult create(CreateCustomerCommand command) {
        return createCustomerUseCase.execute(command);
    }

    public CustomerResult update(
            UUID customerId,
            UpdateCustomerCommand command
    ) {
        return updateCustomerUseCase.execute(customerId, command);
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

    public CustomerResult patch(
            UUID customerId,
            PatchCustomerCommand command
    ) {
        Customer current = findCustomer(customerId);

        UpdateCustomerCommand updateCommand =
                new UpdateCustomerCommand(
                        valueOrDefault(command.name(), current.getName()),
                        valueOrDefault(command.gender(), current.getGender()),
                        valueOrDefault(command.age(), current.getAge()),
                        valueOrDefault(
                                command.identification(),
                                current.getIdentification()
                        ),
                        valueOrDefault(
                                command.address(),
                                current.getAddress()
                        ),
                        valueOrDefault(command.phone(), current.getPhone()),
                        command.password(),
                        valueOrDefault(command.active(), current.isActive())
                );

        return updateCustomerUseCase.execute(customerId, updateCommand);
    }

    private static <T> T valueOrDefault(T value, T defaultValue) {
        return value != null ? value : defaultValue;
    }
}
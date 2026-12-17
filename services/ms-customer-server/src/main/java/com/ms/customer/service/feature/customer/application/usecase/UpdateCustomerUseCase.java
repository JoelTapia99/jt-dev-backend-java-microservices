package com.ms.customer.service.feature.customer.application.usecase;

import com.ms.customer.service.feature.customer.application.contract.PasswordHasher;
import com.ms.customer.service.feature.customer.application.dto.CustomerResult;
import com.ms.customer.service.feature.customer.application.dto.UpdateCustomerCommand;
import com.ms.customer.service.feature.customer.application.exception.CustomerAlreadyExistsException;
import com.ms.customer.service.feature.customer.application.exception.CustomerNotFoundException;
import com.ms.customer.service.feature.customer.application.repository.CustomerRepository;
import com.ms.customer.service.feature.customer.domain.exception.InvalidCustomerException;
import com.ms.customer.service.feature.customer.domain.model.Customer;
import lombok.RequiredArgsConstructor;

import java.util.UUID;

@RequiredArgsConstructor
public class UpdateCustomerUseCase {

    private final CustomerRepository customerRepository;
    private final PasswordHasher passwordHasher;

    public CustomerResult execute(
            UUID customerId,
            UpdateCustomerCommand command
    ) {
        Customer customer = customerRepository
                .findByCustomerId(customerId)
                .orElseThrow(
                        () -> new CustomerNotFoundException(customerId)
                );

        if (command.identification() == null
                || command.identification().isBlank()) {
            throw new InvalidCustomerException(
                    "La identificación es obligatoria"
            );
        }

        String identification = command.identification().strip();

        boolean identificationExists = customerRepository
                .existsByIdentificationAndCustomerIdNot(
                        identification,
                        customerId
                );

        if (identificationExists) {
            throw new CustomerAlreadyExistsException(identification);
        }

        customer.update(
                command.name(),
                command.gender(),
                command.age(),
                identification,
                command.address(),
                command.phone(),
                command.active()
        );

        if (command.password() != null) {
            customer.changePassword(
                    passwordHasher.hash(command.password())
            );
        }

        Customer updatedCustomer = customerRepository.save(customer);

        return CustomerResult.from(updatedCustomer);
    }
}
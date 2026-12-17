package com.ms.customer.service.feature.customer.application.usecase;

import com.ms.customer.service.feature.customer.application.contract.PasswordHasher;
import com.ms.customer.service.feature.customer.application.dto.CreateCustomerCommand;
import com.ms.customer.service.feature.customer.application.dto.CustomerResult;
import com.ms.customer.service.feature.customer.application.exception.CustomerAlreadyExistsException;
import com.ms.customer.service.feature.customer.application.repository.CustomerRepository;
import com.ms.customer.service.feature.customer.domain.exception.InvalidCustomerException;
import com.ms.customer.service.feature.customer.domain.model.Customer;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class CreateCustomerUseCase {

    private final CustomerRepository customerRepository;
    private final PasswordHasher passwordHasher;

    public CustomerResult execute(CreateCustomerCommand command) {

        if (command.identification() == null
                || command.identification().isBlank()) {
            throw new InvalidCustomerException(
                    "La identificación es obligatoria"
            );
        }

        String identification = command.identification().strip();

        if (customerRepository.existsByIdentification(identification)) {
            throw new CustomerAlreadyExistsException(identification);
        }

        String passwordHash = passwordHasher.hash(command.password());

        Customer customer = Customer.create(
                command.name(),
                command.gender(),
                command.age(),
                identification,
                command.address(),
                command.phone(),
                passwordHash,
                command.active()
        );

        Customer savedCustomer = customerRepository.save(customer);

        return CustomerResult.from(savedCustomer);
    }
}
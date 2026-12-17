package com.ms.customer.service.feature.customer.application.usecase;

import com.ms.customer.service.feature.customer.application.contract.PasswordHasher;
import com.ms.customer.service.feature.customer.application.dto.CustomerResult;
import com.ms.customer.service.feature.customer.application.dto.PatchCustomerCommand;
import com.ms.customer.service.feature.customer.application.dto.UpdateCustomerCommand;
import com.ms.customer.service.feature.customer.application.exception.CustomerAlreadyExistsException;
import com.ms.customer.service.feature.customer.application.exception.CustomerNotFoundException;
import com.ms.customer.service.feature.customer.application.repository.CustomerRepository;
import com.ms.customer.service.feature.customer.application.validations.ClazzValidator;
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
        Customer customer = findCustomer(customerId);

        return update(customer, command);
    }

    public CustomerResult executePartial(
            UUID customerId,
            PatchCustomerCommand command
    ) {
        Customer customer = findCustomer(customerId);

        UpdateCustomerCommand updateCommand =
                new UpdateCustomerCommand(
                        ClazzValidator.valueOrDefault(
                                command.name(), customer.getName()
                        ),
                        ClazzValidator.valueOrDefault(
                                command.gender(), customer.getGender()
                        ),
                        ClazzValidator.valueOrDefault(
                                command.age(), customer.getAge()
                        ),
                        ClazzValidator.valueOrDefault(
                                command.identification(),
                                customer.getIdentification()
                        ),
                        ClazzValidator.valueOrDefault(
                                command.address(), customer.getAddress()
                        ),
                        ClazzValidator.valueOrDefault(
                                command.phone(), customer.getPhone()
                        ),
                        command.password(),
                        ClazzValidator.valueOrDefault(
                                command.active(), customer.isActive()
                        )
                );

        return update(customer, updateCommand);
    }

    private Customer findCustomer(UUID customerId) {
        return customerRepository.findByCustomerId(customerId)
                .orElseThrow(
                        () -> new CustomerNotFoundException(customerId)
                );
    }

    private void validateIdentification(
            Customer customer,
            String identification
    ) {
        if (identification == null || identification.isBlank()) {
            throw new InvalidCustomerException(
                    "La identificación es obligatoria"
            );
        }

        String normalizedIdentification = identification.strip();

        if (normalizedIdentification.equals(customer.getIdentification())) {
            return;
        }

        boolean exists = customerRepository
                .existsByIdentificationAndCustomerIdNot(
                        normalizedIdentification,
                        customer.getCustomerId()
                );

        if (exists) {
            throw new CustomerAlreadyExistsException(
                    normalizedIdentification
            );
        }
    }

    private CustomerResult update(
            Customer customer,
            UpdateCustomerCommand command
    ) {
        validateIdentification(customer, command.identification());

        customer.update(
                command.name(),
                command.gender(),
                command.age(),
                command.identification(),
                command.address(),
                command.phone(),
                command.active()
        );

        if (command.password() != null) {
            customer.changePassword(
                    passwordHasher.hash(command.password())
            );
        }

        return CustomerResult.from(
                customerRepository.save(customer)
        );
    }
}
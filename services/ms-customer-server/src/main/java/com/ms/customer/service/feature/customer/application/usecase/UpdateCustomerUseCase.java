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
        return this.update(customerId, command);
    }

    public CustomerResult executePartial(
            UUID customerId,
            PatchCustomerCommand command
    ) {
        return this.patch(customerId, command);
    }

    private Customer getCustomerIfIdExist(UUID customerId) throws CustomerNotFoundException {
        return customerRepository
                .findByCustomerId(customerId)
                .orElseThrow(
                        () -> new CustomerNotFoundException(customerId)
                );
    }

    private void verifyIfIdentificationExist(UUID customerId,
                                             String identification) throws InvalidCustomerException, CustomerAlreadyExistsException {
        if (identification == null
                || identification.isBlank()) {
            throw new InvalidCustomerException(
                    "La identificación es obligatoria"
            );
        }

        identification = identification.strip();

        boolean identificationExists = customerRepository
                .existsByIdentificationAndCustomerIdNot(
                        identification,
                        customerId
                );

        if (identificationExists) {
            throw new CustomerAlreadyExistsException(identification);
        }
    }

    private CustomerResult update(UUID customerId,
                                  UpdateCustomerCommand command) {

        Customer customer = getCustomerIfIdExist(customerId);
        verifyIfIdentificationExist(customerId, command.identification());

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

        Customer updatedCustomer = customerRepository.save(customer);

        return CustomerResult.from(updatedCustomer);
    }

    private CustomerResult patch(UUID customerId, PatchCustomerCommand command) {
        Customer customer = getCustomerIfIdExist(customerId);
        verifyIfIdentificationExist(customerId, command.identification());

        customer.update(
                ClazzValidator.valueOrDefault(command.name(), customer.getName()),
                ClazzValidator.valueOrDefault(command.gender(), customer.getGender()),
                ClazzValidator.valueOrDefault(command.age(), customer.getAge()),
                ClazzValidator.valueOrDefault(command.identification(), customer.getIdentification()),
                ClazzValidator.valueOrDefault(command.address(), customer.getAddress()),
                ClazzValidator.valueOrDefault(command.phone(), customer.getPhone()),
                command.active()
        );

        Customer updatedCustomer = customerRepository.save(customer);

        return CustomerResult.from(updatedCustomer);
    }
}
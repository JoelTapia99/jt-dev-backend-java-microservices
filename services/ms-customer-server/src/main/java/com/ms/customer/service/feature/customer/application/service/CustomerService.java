package com.ms.customer.service.feature.customer.application.service;

import com.ms.customer.service.feature.customer.application.contract.CustomerEventPublisher;
import com.ms.customer.service.feature.customer.application.dto.CreateCustomerCommand;
import com.ms.customer.service.feature.customer.application.dto.CustomerResult;
import com.ms.customer.service.feature.customer.application.dto.PatchCustomerCommand;
import com.ms.customer.service.feature.customer.application.dto.UpdateCustomerCommand;
import com.ms.customer.service.feature.customer.application.event.CustomerEvent;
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
    private final CustomerEventPublisher eventPublisher;

    @Transactional
    public CustomerResult create(CreateCustomerCommand command) {

        CustomerResult result = createCustomerUseCase.execute(command);

        eventPublisher.created(toEvent(result));

        return result;
    }

    @Transactional
    public CustomerResult update(
            UUID customerId,
            UpdateCustomerCommand command
    ) {
        CustomerResult result =
                updateCustomerUseCase.execute(customerId, command);

        eventPublisher.updated(toEvent(result));

        return result;
    }

    @Transactional
    public CustomerResult patch(
            UUID customerId,
            PatchCustomerCommand command
    ) {
        CustomerResult result =
                updateCustomerUseCase.executePartial(customerId, command);

        eventPublisher.updated(toEvent(result));

        return result;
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

        eventPublisher.deleted(CustomerEvent.from(customer));
    }

    private Customer findCustomer(UUID customerId) {
        return customerRepository.findByCustomerId(customerId)
                .orElseThrow(
                        () -> new CustomerNotFoundException(customerId)
                );
    }

    private CustomerEvent toEvent(CustomerResult result) {

        return new CustomerEvent(
                result.customerId(),
                result.name(),
                result.active()
        );
    }
}
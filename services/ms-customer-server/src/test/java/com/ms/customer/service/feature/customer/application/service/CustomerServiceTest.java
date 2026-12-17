package com.ms.customer.service.feature.customer.application.service;

import com.ms.customer.service.feature.customer.application.contract.CustomerEventPublisher;
import com.ms.customer.service.feature.customer.application.dto.CreateCustomerCommand;
import com.ms.customer.service.feature.customer.application.dto.CustomerResult;
import com.ms.customer.service.feature.customer.application.exception.CustomerNotFoundException;
import com.ms.customer.service.feature.customer.application.repository.CustomerRepository;
import com.ms.customer.service.feature.customer.application.usecase.CreateCustomerUseCase;
import com.ms.customer.service.feature.customer.application.usecase.UpdateCustomerUseCase;
import com.ms.customer.service.feature.customer.application.event.CustomerEvent;
import com.ms.customer.service.feature.customer.domain.enums.Gender;
import com.ms.customer.service.feature.customer.domain.model.Customer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock private CustomerRepository repository;
    @Mock private CreateCustomerUseCase createUseCase;
    @Mock private UpdateCustomerUseCase updateUseCase;
    @Mock private CustomerEventPublisher eventPublisher;

    private CustomerService service;

    @BeforeEach
    void setUp() {
        service = new CustomerService(
                repository, createUseCase, updateUseCase, eventPublisher);
    }

    @Test
    void shouldPublishCustomerCreatedEvent() {
        CreateCustomerCommand command = new CreateCustomerCommand(
                "Jose", Gender.MALE, 30, "123", "Address",
                "Phone", "secret", true);
        CustomerResult result = new CustomerResult(
                UUID.randomUUID(), "Jose", Gender.MALE, 30,
                "123", "Address", "Phone", true);
        when(createUseCase.execute(command)).thenReturn(result);

        CustomerResult actual = service.create(command);

        assertEquals(result, actual);
        verify(eventPublisher).created(argThat(event ->
                event.customerId().equals(result.customerId())
                        && event.active()));
    }

    @Test
    void shouldRejectCustomerNotFoundWithoutDeletion() {
        UUID id = UUID.randomUUID();
        when(repository.findByCustomerId(id)).thenReturn(Optional.empty());

        assertThrows(CustomerNotFoundException.class,
                () -> service.delete(id));

        verify(repository, never()).delete(any(Customer.class));
    }

    @Test
    void shouldDeleteExistingCustomerAndPublishEvent() {

        Customer customer = Customer.create(
                "Jose",
                Gender.MALE,
                30,
                "1712345678",
                "Address",
                "098254785",
                "hash",
                true
        );

        UUID customerId = customer.getCustomerId();

        when(repository.findByCustomerId(customerId))
                .thenReturn(Optional.of(customer));

        service.delete(customerId);

        verify(repository).delete(customer);

        verify(eventPublisher).deleted(
                CustomerEvent.from(customer)
        );
    }
}

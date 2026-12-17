package com.ms.customer.service.feature.customer.application.usecase;

import com.ms.customer.service.feature.customer.application.contract.PasswordHasher;
import com.ms.customer.service.feature.customer.application.dto.CreateCustomerCommand;
import com.ms.customer.service.feature.customer.application.dto.CustomerResult;
import com.ms.customer.service.feature.customer.application.exception.CustomerAlreadyExistsException;
import com.ms.customer.service.feature.customer.application.repository.CustomerRepository;
import com.ms.customer.service.feature.customer.domain.enums.Gender;
import com.ms.customer.service.feature.customer.domain.model.Customer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CreateCustomerUseCaseTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private PasswordHasher passwordHasher;

    private CreateCustomerUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new CreateCustomerUseCase(customerRepository, passwordHasher);
    }

    @Test
    void shouldCreateCustomerAndHashPassword() {
        CreateCustomerCommand command = new CreateCustomerCommand(
                "Jose Lema", Gender.MALE, 30, "1712345678",
                "Otavalo", "098254785", "secret", true);
        when(customerRepository.existsByIdentification("1712345678")).thenReturn(false);
        when(passwordHasher.hash("secret")).thenReturn("hashed-secret");
        when(customerRepository.save(any(Customer.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CustomerResult result = useCase.execute(command);

        assertEquals("Jose Lema", result.name());
        assertTrue(result.active());
        verify(passwordHasher).hash("secret");
        verify(customerRepository).save(argThat(customer ->
                "hashed-secret".equals(customer.getPasswordHash())));
    }

    @Test
    void shouldRejectDuplicateIdentificationWithoutWrites() {
        CreateCustomerCommand command = new CreateCustomerCommand(
                "Jose Lema", Gender.MALE, 30, "1712345678",
                "Otavalo", "098254785", "secret", true);
        when(customerRepository.existsByIdentification("1712345678")).thenReturn(true);

        assertThrows(CustomerAlreadyExistsException.class,
                () -> useCase.execute(command));

        verify(passwordHasher, never()).hash(anyString());
        verify(customerRepository, never()).save(any(Customer.class));
    }
}

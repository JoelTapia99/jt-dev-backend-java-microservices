package com.ms.account.service.feature.account.application.usecase;

import com.ms.account.service.feature.account.application.dto.CreateAccountCommand;
import com.ms.account.service.feature.account.application.exception.AccountAlreadyExistsException;
import com.ms.account.service.feature.account.application.exception.CustomerReferenceNotFoundException;
import com.ms.account.service.feature.account.application.repository.AccountRepository;
import com.ms.account.service.feature.account.domain.enums.AccountType;
import com.ms.account.service.feature.account.domain.exception.InvalidAccountException;
import com.ms.account.service.feature.account.domain.model.Account;
import com.ms.account.service.feature.customerreference.application.repository.CustomerReferenceRepository;
import com.ms.account.service.feature.customerreference.domain.model.CustomerReference;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CreateAccountUseCaseTest {

    @Mock private AccountRepository accountRepository;
    @Mock private CustomerReferenceRepository customerReferenceRepository;
    private CreateAccountUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new CreateAccountUseCase(accountRepository, customerReferenceRepository);
    }

    @Test
    void shouldCreateAccountForActiveCustomerReference() {
        UUID customerId = UUID.randomUUID();
        when(customerReferenceRepository.findById(customerId))
                .thenReturn(Optional.of(new CustomerReference(customerId, "Jose", true)));
        when(accountRepository.existsByAccountNumber("478758")).thenReturn(false);
        when(accountRepository.save(any(Account.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var result = useCase.execute(new CreateAccountCommand(
                customerId, "478758", AccountType.SAVINGS,
                new BigDecimal("1000.00"), true));

        assertEquals("478758", result.accountNumber());
        verify(accountRepository).save(any(Account.class));
    }

    @Test
    void shouldRejectMissingCustomerReference() {
        UUID customerId = UUID.randomUUID();
        when(customerReferenceRepository.findById(customerId))
                .thenReturn(Optional.empty());

        assertThrows(CustomerReferenceNotFoundException.class,
                () -> useCase.execute(new CreateAccountCommand(
                        customerId, "478758", AccountType.SAVINGS,
                        new BigDecimal("1000.00"), true)));
        verifyNoInteractions(accountRepository);
    }

    @Test
    void shouldRejectInactiveCustomerReference() {
        UUID customerId = UUID.randomUUID();
        when(customerReferenceRepository.findById(customerId))
                .thenReturn(Optional.of(new CustomerReference(customerId, "Jose", false)));

        assertThrows(InvalidAccountException.class,
                () -> useCase.execute(new CreateAccountCommand(
                        customerId, "478758", AccountType.SAVINGS,
                        new BigDecimal("1000.00"), true)));
        verify(accountRepository, never()).save(any(Account.class));
    }

    @Test
    void shouldRejectDuplicateAccountNumber() {
        UUID customerId = UUID.randomUUID();
        when(customerReferenceRepository.findById(customerId))
                .thenReturn(Optional.of(new CustomerReference(customerId, "Jose", true)));
        when(accountRepository.existsByAccountNumber("478758")).thenReturn(true);

        assertThrows(AccountAlreadyExistsException.class,
                () -> useCase.execute(new CreateAccountCommand(
                        customerId, "478758", AccountType.SAVINGS,
                        new BigDecimal("1000.00"), true)));
        verify(accountRepository, never()).save(any(Account.class));
    }
}

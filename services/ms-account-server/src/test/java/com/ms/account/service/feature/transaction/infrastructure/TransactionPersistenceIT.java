package com.ms.account.service.feature.transaction.infrastructure;

import com.ms.account.service.feature.account.domain.enums.AccountType;
import com.ms.account.service.feature.account.infrastructure.persistence.entity.AccountEntity;
import com.ms.account.service.feature.account.infrastructure.persistence.repository.AccountJpaRepository;
import com.ms.account.service.feature.customerreference.infrastructure.persistence.entity.CustomerReferenceEntity;
import com.ms.account.service.feature.customerreference.infrastructure.persistence.repository.CustomerReferenceJpaRepository;
import com.ms.account.service.feature.transaction.application.dto.CreateTransactionCommand;
import com.ms.account.service.feature.transaction.application.dto.TransactionResult;
import com.ms.account.service.feature.transaction.application.dto.UpdateTransactionCommand;
import com.ms.account.service.feature.transaction.application.service.TransactionService;
import com.ms.account.service.feature.transaction.domain.enums.TransactionType;
import com.ms.account.service.feature.transaction.infrastructure.persistence.repository.TransactionJpaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {
        "spring.cloud.config.enabled=false",
        "eureka.client.enabled=false",
        "spring.rabbitmq.listener.simple.auto-startup=false",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@Testcontainers(disabledWithoutDocker = true)
class TransactionPersistenceIT {

    @Container
    static PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:17");

    @DynamicPropertySource
    static void configure(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.datasource.driver-class-name",
                () -> "org.postgresql.Driver");
    }

    @Autowired private AccountJpaRepository accountJpaRepository;
    @Autowired private CustomerReferenceJpaRepository customerReferenceJpaRepository;
    @Autowired private TransactionJpaRepository transactionJpaRepository;
    @Autowired private TransactionService transactionService;

    private AccountEntity account;

    @BeforeEach
    void setUp() {
        transactionJpaRepository.deleteAll();
        accountJpaRepository.deleteAll();
        customerReferenceJpaRepository.deleteAll();

        UUID customerId = UUID.randomUUID();
        CustomerReferenceEntity customer = new CustomerReferenceEntity();
        customer.setCustomerId(customerId);
        customer.setName("Jose Lema");
        customer.setActive(true);
        customerReferenceJpaRepository.saveAndFlush(customer);

        account = new AccountEntity();
        account.setId(UUID.randomUUID());
        account.setCustomerId(customerId);
        account.setAccountNumber("478758");
        account.setAccountType(AccountType.SAVINGS);
        account.setInitialBalance(new BigDecimal("1000.00"));
        account.setAvailableBalance(new BigDecimal("1000.00"));
        account.setActive(true);
        account.setVersion(0L);
        accountJpaRepository.saveAndFlush(account);
    }

    @Test
    void shouldPersistDepositAndWithdrawalAndMaintainCommittedBalances() {
        TransactionResult deposit = transactionService.create(
                new CreateTransactionCommand(
                        account.getId(), TransactionType.DEPOSIT,
                        new BigDecimal("500.00")));
        TransactionResult withdrawal = transactionService.create(
                new CreateTransactionCommand(
                        account.getId(), TransactionType.WITHDRAWAL,
                        new BigDecimal("-300.00")));

        assertEquals(new BigDecimal("1200.00"),
                accountJpaRepository.findById(account.getId()).orElseThrow()
                        .getAvailableBalance());
        assertEquals(2, transactionJpaRepository
                .findAllByAccountIdOrderBySequenceAsc(account.getId()).size());

        assertThrows(com.ms.account.service.feature.account.domain.exception.InsufficientBalanceException.class,
                () -> transactionService.create(new CreateTransactionCommand(
                        account.getId(), TransactionType.WITHDRAWAL,
                        new BigDecimal("-1500.00"))));

        assertEquals(new BigDecimal("1200.00"),
                accountJpaRepository.findById(account.getId()).orElseThrow()
                        .getAvailableBalance());
        assertEquals(2, transactionJpaRepository
                .findAllByAccountIdOrderBySequenceAsc(account.getId()).size());

        transactionService.update(deposit.id(),
                new UpdateTransactionCommand(
                        TransactionType.DEPOSIT, new BigDecimal("200.00")));

        assertEquals(new BigDecimal("900.00"),
                accountJpaRepository.findById(account.getId()).orElseThrow()
                        .getAvailableBalance());

        transactionService.delete(deposit.id());

        assertEquals(new BigDecimal("700.00"),
                accountJpaRepository.findById(account.getId()).orElseThrow()
                        .getAvailableBalance());
        assertEquals(1, transactionJpaRepository
                .findAllByAccountIdOrderBySequenceAsc(account.getId()).size());
    }
}

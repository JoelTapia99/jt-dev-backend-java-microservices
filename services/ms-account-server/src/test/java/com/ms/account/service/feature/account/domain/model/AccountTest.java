package com.ms.account.service.feature.account.domain.model;

import com.ms.account.service.feature.account.domain.enums.AccountType;
import com.ms.account.service.feature.account.domain.exception.InsufficientBalanceException;
import com.ms.account.service.feature.account.domain.exception.InvalidAccountException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class AccountTest {

    @Test
    void shouldCreateAccountSuccessfully() {

        Account account = createAccount();

        assertNotNull(account.getId());
        assertNotNull(account.getCustomerId());
        assertEquals("478758", account.getAccountNumber());
        assertEquals(AccountType.SAVINGS, account.getAccountType());
        assertEquals(new BigDecimal("1000.00"), account.getInitialBalance());
        assertEquals(new BigDecimal("1000.00"), account.getAvailableBalance());
        assertTrue(account.isActive());
        assertNull(account.getVersion());
    }

    @Test
    void shouldRejectNegativeInitialBalance() {

        assertThrows(
                InvalidAccountException.class,
                () -> Account.create(
                        UUID.randomUUID(),
                        "478758",
                        AccountType.SAVINGS,
                        new BigDecimal("-100.00"),
                        true
                )
        );
    }

    @Test
    void shouldRejectInvalidAccountNumbers() {
        assertThrows(InvalidAccountException.class,
                () -> Account.create(UUID.randomUUID(), "123", AccountType.SAVINGS,
                        new BigDecimal("100.00"), true));
        assertThrows(InvalidAccountException.class,
                () -> Account.create(UUID.randomUUID(), "ABC478758", AccountType.SAVINGS,
                        new BigDecimal("100.00"), true));
    }

    @Test
    void shouldDepositSuccessfully() {

        Account account = createAccount();

        account.deposit(new BigDecimal("250.00"));

        assertEquals(
                new BigDecimal("1250.00"),
                account.getAvailableBalance()
        );

        assertEquals(
                new BigDecimal("1000.00"),
                account.getInitialBalance()
        );
    }

    @Test
    void shouldWithdrawSuccessfully() {

        Account account = createAccount();

        account.withdraw(new BigDecimal("250.00"));

        assertEquals(
                new BigDecimal("750.00"),
                account.getAvailableBalance()
        );
    }

    @Test
    void shouldRejectInsufficientBalance() {

        Account account = createAccount();

        InsufficientBalanceException exception =
                assertThrows(
                        InsufficientBalanceException.class,
                        () -> account.withdraw(
                                new BigDecimal("1500.00")
                        )
                );

        assertEquals(
                "Saldo no disponible",
                exception.getMessage()
        );

        assertEquals(
                new BigDecimal("1000.00"),
                account.getAvailableBalance()
        );
    }

    @Test
    void shouldAllowWithdrawEntireBalance() {

        Account account = createAccount();

        account.withdraw(new BigDecimal("1000.00"));

        assertEquals(
                new BigDecimal("0.00"),
                account.getAvailableBalance()
        );
    }

    @Test
    void shouldRejectOperationsOnInactiveAccount() {

        Account account = createAccount();

        account.deactivate();

        assertThrows(
                InvalidAccountException.class,
                () -> account.deposit(new BigDecimal("100.00"))
        );

        assertThrows(
                InvalidAccountException.class,
                () -> account.withdraw(new BigDecimal("100.00"))
        );
    }

    @Test
    void shouldRejectNegativeDeposit() {

        Account account = createAccount();

        assertThrows(
                InvalidAccountException.class,
                () -> account.deposit(new BigDecimal("-50.00"))
        );
    }

    @Test
    void shouldRejectInvalidMonetaryPrecision() {

        Account account = createAccount();

        assertThrows(
                InvalidAccountException.class,
                () -> account.deposit(new BigDecimal("10.123"))
        );
    }

    @Test
    void shouldUpdateAccountWithoutChangingBalance() {

        Account account = createAccount();

        account.update(AccountType.CHECKING, false);

        assertEquals(
                AccountType.CHECKING,
                account.getAccountType()
        );

        assertFalse(account.isActive());

        assertEquals(
                new BigDecimal("1000.00"),
                account.getAvailableBalance()
        );
    }

    private Account createAccount() {

        return Account.create(
                UUID.randomUUID(),
                "478758",
                AccountType.SAVINGS,
                new BigDecimal("1000.00"),
                true
        );
    }
}
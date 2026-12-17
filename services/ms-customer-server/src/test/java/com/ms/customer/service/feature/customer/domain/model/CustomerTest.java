package com.ms.customer.service.feature.customer.domain.model;

import com.ms.customer.service.feature.customer.domain.enums.Gender;
import com.ms.customer.service.feature.customer.domain.exception.InvalidCustomerException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CustomerTest {

    @Test
    void shouldCreateCustomerSuccessfully() {

        Customer customer = createCustomer();

        assertNotNull(customer.getId());
        assertNotNull(customer.getCustomerId());
        assertEquals("Jose Lema", customer.getName());
        assertEquals("1712345678", customer.getIdentification());
        assertTrue(customer.isActive());
    }

    @Test
    void shouldRejectNegativeAge() {

        assertThrows(
                InvalidCustomerException.class,
                () -> Customer.create(
                        "Jose Lema",
                        Gender.MALE,
                        -1,
                        "1712345678",
                        "Otavalo",
                        "098254785",
                        "test-password-hash",
                        true
                )
        );
    }

    @Test
    void shouldRejectEmptyName() {

        assertThrows(
                InvalidCustomerException.class,
                () -> Customer.create(
                        "",
                        Gender.MALE,
                        30,
                        "1712345678",
                        "Otavalo",
                        "098254785",
                        "test-password-hash",
                        true
                )
        );
    }

    @Test
    void shouldRejectMissingRequiredFields() {
        assertThrows(InvalidCustomerException.class,
                () -> Customer.create(" ", Gender.MALE, 30, "1712345678",
                        "Otavalo", "098254785", "test-password-hash", true));
        assertThrows(InvalidCustomerException.class,
                () -> Customer.create("Jose Lema", null, 30, "1712345678",
                        "Otavalo", "098254785", "test-password-hash", true));
        assertThrows(InvalidCustomerException.class,
                () -> Customer.create("Jose Lema", Gender.MALE, 30, " ",
                        "Otavalo", "098254785", "test-password-hash", true));
    }

    @Test
    void shouldRejectInvalidPasswordHash() {
        assertThrows(InvalidCustomerException.class,
                () -> Customer.create("Jose Lema", Gender.MALE, 30,
                        "1712345678", "Otavalo", "098254785", " ", true));
    }

    @Test
    void shouldDeactivateCustomer() {

        Customer customer = createCustomer();

        customer.deactivate();

        assertFalse(customer.isActive());
    }

    @Test
    void shouldActivateCustomer() {

        Customer customer = createCustomer();

        customer.deactivate();
        customer.activate();

        assertTrue(customer.isActive());
    }

    private Customer createCustomer() {

        return Customer.create(
                "Jose Lema",
                Gender.MALE,
                30,
                "1712345678",
                "Otavalo",
                "098254785",
                "test-password-hash",
                true
        );
    }
}
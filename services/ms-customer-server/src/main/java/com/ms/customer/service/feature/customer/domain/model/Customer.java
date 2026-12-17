package com.ms.customer.service.feature.customer.domain.model;

import com.ms.customer.service.feature.customer.domain.enums.Gender;
import com.ms.customer.service.feature.customer.domain.exception.InvalidCustomerException;
import lombok.Getter;

import java.util.UUID;

@Getter
public class Customer extends Person {

    private final UUID customerId;
    private String passwordHash;
    private boolean active;

    private Customer(
            UUID id,
            UUID customerId,
            String name,
            Gender gender,
            Integer age,
            String identification,
            String address,
            String phone,
            String passwordHash,
            boolean active
    ) {
        super(
                id,
                name,
                gender,
                age,
                identification,
                address,
                phone
        );

        if (customerId == null) {
            throw new InvalidCustomerException(
                    "El identificador del cliente es obligatorio"
            );
        }

        this.customerId = customerId;
        this.changePassword(passwordHash);
        this.active = active;
    }

    public static Customer create(
            String name,
            Gender gender,
            Integer age,
            String identification,
            String address,
            String phone,
            String passwordHash,
            boolean active
    ) {
        return new Customer(
                UUID.randomUUID(),
                UUID.randomUUID(),
                name,
                gender,
                age,
                identification,
                address,
                phone,
                passwordHash,
                active
        );
    }

    public static Customer restore(
            UUID id,
            UUID customerId,
            String name,
            Gender gender,
            Integer age,
            String identification,
            String address,
            String phone,
            String passwordHash,
            boolean active
    ) {
        return new Customer(
                id,
                customerId,
                name,
                gender,
                age,
                identification,
                address,
                phone,
                passwordHash,
                active
        );
    }

    public void update(
            String name,
            Gender gender,
            Integer age,
            String identification,
            String address,
            String phone,
            boolean active
    ) {
        this.updatePersonalInformation(
                name,
                gender,
                age,
                identification,
                address,
                phone
        );

        this.active = active;
    }

    public void changePassword(String passwordHash) {
        if (passwordHash == null
                || passwordHash.isBlank()
                || passwordHash.length() > 255) {
            throw new InvalidCustomerException(
                    "La contraseña procesada no es válida"
            );
        }

        this.passwordHash = passwordHash;
    }

    public void activate() {
        this.active = true;
    }

    public void deactivate() {
        this.active = false;
    }
}
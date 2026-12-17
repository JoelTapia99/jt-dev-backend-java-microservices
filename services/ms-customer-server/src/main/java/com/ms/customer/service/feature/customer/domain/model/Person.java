package com.ms.customer.service.feature.customer.domain.model;

import com.ms.customer.service.feature.customer.domain.enums.Gender;
import com.ms.customer.service.feature.customer.domain.exception.InvalidCustomerException;
import com.ms.customer.service.feature.customer.domain.validation.TextValidation;
import lombok.Getter;

import java.util.UUID;

@Getter
public abstract class Person {

    private final UUID id;
    private String name;
    private Gender gender;
    private Integer age;
    private String identification;
    private String address;
    private String phone;

    protected Person(UUID id, String name, Gender gender, Integer age, String identification, String address, String phone) {
        if (id == null) {
            throw new InvalidCustomerException("El ID es obligatorio");
        }

        this.id = id;

        this.updatePersonalInformation(name, gender, age, identification, address, phone);
    }

    protected final void updatePersonalInformation(String name, Gender gender, Integer age, String identification, String address, String phone) {
        TextValidation.requiredAndMaxLength(name, "El nombre", 150);
        TextValidation.requiredAndMaxLength(identification, "La identificación", 30);
        TextValidation.requiredAndMaxLength(address, "La dirección", 255);
        TextValidation.requiredAndMaxLength(phone, "El teléfono", 30);

        if (gender == null) {
            throw new InvalidCustomerException("El género es obligatorio");
        }

        if (age == null || age < 0 || age > 150) {
            throw new InvalidCustomerException("La edad debe estar entre 0 y 150 años");
        }

        this.name = name.strip();
        this.gender = gender;
        this.age = age;
        this.identification = identification.strip();
        this.address = address.strip();
        this.phone = phone.strip();
    }
}
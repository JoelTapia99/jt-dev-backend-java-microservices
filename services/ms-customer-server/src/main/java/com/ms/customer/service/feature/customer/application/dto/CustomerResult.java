package com.ms.customer.service.feature.customer.application.dto;

import com.ms.customer.service.feature.customer.domain.enums.Gender;
import com.ms.customer.service.feature.customer.domain.model.Customer;

import java.util.UUID;

public record CustomerResult(
        UUID customerId,
        String name,
        Gender gender,
        Integer age,
        String identification,
        String address,
        String phone,
        boolean active
) {

    public static CustomerResult from(Customer customer) {
        return new CustomerResult(
                customer.getCustomerId(),
                customer.getName(),
                customer.getGender(),
                customer.getAge(),
                customer.getIdentification(),
                customer.getAddress(),
                customer.getPhone(),
                customer.isActive()
        );
    }
}
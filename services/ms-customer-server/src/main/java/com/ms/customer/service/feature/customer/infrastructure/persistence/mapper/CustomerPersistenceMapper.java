package com.ms.customer.service.feature.customer.infrastructure.persistence.mapper;

import com.ms.customer.service.feature.customer.domain.model.Customer;
import com.ms.customer.service.feature.customer.infrastructure.persistence.entity.CustomerEntity;
import org.springframework.stereotype.Component;

@Component
public class CustomerPersistenceMapper {

    public CustomerEntity toEntity(Customer customer) {

        CustomerEntity entity = new CustomerEntity();

        entity.setId(customer.getId());
        entity.setCustomerId(customer.getCustomerId());
        entity.setName(customer.getName());
        entity.setGender(customer.getGender());
        entity.setAge(customer.getAge());
        entity.setIdentification(customer.getIdentification());
        entity.setAddress(customer.getAddress());
        entity.setPhone(customer.getPhone());
        entity.setPasswordHash(customer.getPasswordHash());
        entity.setActive(customer.isActive());

        return entity;
    }

    public Customer toDomain(CustomerEntity entity) {

        return Customer.restore(
                entity.getId(),
                entity.getCustomerId(),
                entity.getName(),
                entity.getGender(),
                entity.getAge(),
                entity.getIdentification(),
                entity.getAddress(),
                entity.getPhone(),
                entity.getPasswordHash(),
                entity.isActive()
        );
    }
}
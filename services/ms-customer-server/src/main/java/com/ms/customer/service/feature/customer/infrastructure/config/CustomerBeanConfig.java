package com.ms.customer.service.feature.customer.infrastructure.config;

import com.ms.customer.service.feature.customer.application.contract.CustomerEventPublisher;
import com.ms.customer.service.feature.customer.application.contract.PasswordHasher;
import com.ms.customer.service.feature.customer.application.repository.CustomerRepository;
import com.ms.customer.service.feature.customer.application.service.CustomerService;
import com.ms.customer.service.feature.customer.application.usecase.CreateCustomerUseCase;
import com.ms.customer.service.feature.customer.application.usecase.UpdateCustomerUseCase;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CustomerBeanConfig {

    @Bean
    public CreateCustomerUseCase createCustomerUseCase(
            CustomerRepository customerRepository,
            PasswordHasher passwordHasher
    ) {
        return new CreateCustomerUseCase(
                customerRepository,
                passwordHasher
        );
    }

    @Bean
    public UpdateCustomerUseCase updateCustomerUseCase(
            CustomerRepository customerRepository,
            PasswordHasher passwordHasher
    ) {
        return new UpdateCustomerUseCase(
                customerRepository,
                passwordHasher
        );
    }

    @Bean
    public CustomerService customerService(
            CustomerRepository customerRepository,
            CreateCustomerUseCase createCustomerUseCase,
            UpdateCustomerUseCase updateCustomerUseCase,
            CustomerEventPublisher eventPublisher
    ) {
        return new CustomerService(
                customerRepository,
                createCustomerUseCase,
                updateCustomerUseCase,
                eventPublisher
        );
    }
}
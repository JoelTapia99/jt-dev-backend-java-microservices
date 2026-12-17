package com.ms.customer.service.feature.customer.application.contract;

public interface PasswordHasher {

    String hash(String password);
}
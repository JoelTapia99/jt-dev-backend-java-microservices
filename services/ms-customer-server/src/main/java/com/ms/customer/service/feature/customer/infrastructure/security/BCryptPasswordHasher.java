package com.ms.customer.service.feature.customer.infrastructure.security;

import com.ms.customer.service.feature.customer.application.contract.PasswordHasher;
import com.ms.customer.service.feature.customer.domain.exception.InvalidCustomerException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

@Component
public class BCryptPasswordHasher implements PasswordHasher {

    private final BCryptPasswordEncoder encoder =
            new BCryptPasswordEncoder(12);

    @Override
    public String hash(String password) {

        if (password == null
                || password.isBlank()
                || password.length() < 4) {
            throw new InvalidCustomerException(
                    "La contraseña debe contener al menos 4 caracteres"
            );
        }

        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new InvalidCustomerException(
                    "La contraseña supera la longitud permitida"
            );
        }

        return encoder.encode(password);
    }
}
package com.ms.customer.service.feature.customer.api.dto.request;

import com.ms.customer.service.feature.customer.domain.enums.Gender;
import jakarta.validation.constraints.*;

public record CreateCustomerRequest(

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 150)
        String name,

        @NotNull(message = "El género es obligatorio")
        Gender gender,

        @NotNull(message = "La edad es obligatoria")
        @Min(value = 0, message = "La edad no puede ser negativa")
        @Max(value = 150, message = "La edad no es válida")
        Integer age,

        @NotBlank(message = "La identificación es obligatoria")
        @Size(max = 30)
        String identification,

        @NotBlank(message = "La dirección es obligatoria")
        @Size(max = 255)
        String address,

        @NotBlank(message = "El teléfono es obligatorio")
        @Size(max = 30)
        String phone,

        @NotBlank(message = "La contraseña es obligatoria")
        @Size(min = 4, max = 72)
        String password,

        @NotNull(message = "El estado es obligatorio")
        Boolean active
) {
}
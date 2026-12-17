package com.ms.customer.service.feature.customer.api.dto.request;

import com.ms.customer.service.feature.customer.domain.enums.Gender;
import jakarta.validation.constraints.*;

public record PatchCustomerRequest(

        @Size(min = 1, max = 150)
        String name,

        Gender gender,

        @Min(0)
        @Max(150)
        Integer age,

        @Size(min = 1, max = 30)
        String identification,

        @Size(min = 1, max = 255)
        String address,

        @Size(min = 1, max = 30)
        String phone,

        @Size(min = 4, max = 72)
        String password,

        Boolean active
) {
}
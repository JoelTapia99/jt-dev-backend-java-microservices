package com.ms.customer.service.feature.customer.api.mapper;

import com.ms.customer.service.feature.customer.api.dto.request.CreateCustomerRequest;
import com.ms.customer.service.feature.customer.api.dto.request.PatchCustomerRequest;
import com.ms.customer.service.feature.customer.api.dto.request.UpdateCustomerRequest;
import com.ms.customer.service.feature.customer.api.dto.response.CustomerResponse;
import com.ms.customer.service.feature.customer.application.dto.CreateCustomerCommand;
import com.ms.customer.service.feature.customer.application.dto.CustomerResult;
import com.ms.customer.service.feature.customer.application.dto.PatchCustomerCommand;
import com.ms.customer.service.feature.customer.application.dto.UpdateCustomerCommand;
import org.springframework.stereotype.Component;

@Component
public class CustomerApiMapper {

    public CreateCustomerCommand toCommand(
            CreateCustomerRequest request
    ) {
        return new CreateCustomerCommand(
                request.name(),
                request.gender(),
                request.age(),
                request.identification(),
                request.address(),
                request.phone(),
                request.password(),
                request.active()
        );
    }

    public UpdateCustomerCommand toCommand(
            UpdateCustomerRequest request
    ) {
        return new UpdateCustomerCommand(
                request.name(),
                request.gender(),
                request.age(),
                request.identification(),
                request.address(),
                request.phone(),
                request.password(),
                request.active()
        );
    }

    public CustomerResponse toResponse(CustomerResult result) {

        return new CustomerResponse(
                result.customerId(),
                result.name(),
                result.gender(),
                result.age(),
                result.identification(),
                result.address(),
                result.phone(),
                result.active()
        );
    }

    public PatchCustomerCommand toCommand(
            PatchCustomerRequest request
    ) {
        return new PatchCustomerCommand(
                request.name(),
                request.gender(),
                request.age(),
                request.identification(),
                request.address(),
                request.phone(),
                request.password(),
                request.active()
        );
    }
}
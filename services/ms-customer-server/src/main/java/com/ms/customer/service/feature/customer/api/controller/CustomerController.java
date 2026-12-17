package com.ms.customer.service.feature.customer.api.controller;

import com.ms.customer.service.feature.customer.api.dto.request.CreateCustomerRequest;
import com.ms.customer.service.feature.customer.api.dto.request.PatchCustomerRequest;
import com.ms.customer.service.feature.customer.api.dto.request.UpdateCustomerRequest;
import com.ms.customer.service.feature.customer.api.dto.response.CustomerResponse;
import com.ms.customer.service.feature.customer.api.mapper.CustomerApiMapper;
import com.ms.customer.service.feature.customer.application.service.CustomerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/clientes")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;
    private final CustomerApiMapper mapper;

    @PostMapping
    public ResponseEntity<CustomerResponse> create(
            @Valid @RequestBody CreateCustomerRequest request
    ) {
        CustomerResponse response = mapper.toResponse(
                customerService.create(mapper.toCommand(request))
        );

        URI location = URI.create(
                "/clientes/" + response.customerId()
        );

        return ResponseEntity.created(location).body(response);
    }

    @GetMapping
    public ResponseEntity<List<CustomerResponse>> findAll() {

        List<CustomerResponse> customers = customerService.findAll()
                .stream()
                .map(mapper::toResponse)
                .toList();

        return ResponseEntity.ok(customers);
    }

    @GetMapping("/{customerId}")
    public ResponseEntity<CustomerResponse> findById(
            @PathVariable UUID customerId
    ) {
        CustomerResponse response = mapper.toResponse(
                customerService.findById(customerId)
        );

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{customerId}")
    public ResponseEntity<CustomerResponse> update(
            @PathVariable UUID customerId,
            @Valid @RequestBody UpdateCustomerRequest request
    ) {
        CustomerResponse response = mapper.toResponse(
                customerService.update(
                        customerId,
                        mapper.toCommand(request)
                )
        );

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{customerId}")
    public ResponseEntity<Void> delete(
            @PathVariable UUID customerId
    ) {
        customerService.delete(customerId);

        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{customerId}")
    public ResponseEntity<CustomerResponse> patch(
            @PathVariable UUID customerId,
            @Valid @RequestBody PatchCustomerRequest request
    ) {
        CustomerResponse response = mapper.toResponse(
                customerService.patch(
                        customerId,
                        mapper.toCommand(request)
                )
        );

        return ResponseEntity.ok(response);
    }
}
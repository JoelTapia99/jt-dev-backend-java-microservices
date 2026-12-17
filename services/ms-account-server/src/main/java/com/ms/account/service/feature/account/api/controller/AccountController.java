package com.ms.account.service.feature.account.api.controller;

import com.ms.account.service.feature.account.api.dto.request.CreateAccountRequest;
import com.ms.account.service.feature.account.api.dto.request.PatchAccountRequest;
import com.ms.account.service.feature.account.api.dto.request.UpdateAccountRequest;
import com.ms.account.service.feature.account.api.dto.response.AccountResponse;
import com.ms.account.service.feature.account.api.mapper.AccountApiMapper;
import com.ms.account.service.feature.account.application.service.AccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/cuentas")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;
    private final AccountApiMapper mapper;

    @PostMapping
    public ResponseEntity<AccountResponse> create(
            @Valid @RequestBody CreateAccountRequest request
    ) {
        AccountResponse response = mapper.toResponse(
                accountService.create(mapper.toCommand(request))
        );

        URI location = URI.create(
                "/cuentas/" + response.id()
        );

        return ResponseEntity.created(location).body(response);
    }

    @GetMapping
    public ResponseEntity<List<AccountResponse>> findAll(
            @RequestParam(required = false) UUID customerId
    ) {
        List<AccountResponse> accounts =
                accountService.findAll(customerId)
                        .stream()
                        .map(mapper::toResponse)
                        .toList();

        return ResponseEntity.ok(accounts);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AccountResponse> findById(
            @PathVariable UUID id
    ) {
        AccountResponse response = mapper.toResponse(
                accountService.findById(id)
        );

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AccountResponse> update(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateAccountRequest request
    ) {
        AccountResponse response = mapper.toResponse(
                accountService.update(
                        id,
                        mapper.toCommand(request)
                )
        );

        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<AccountResponse> patch(
            @PathVariable UUID id,
            @Valid @RequestBody PatchAccountRequest request
    ) {
        AccountResponse response = mapper.toResponse(
                accountService.patch(
                        id,
                        mapper.toCommand(request)
                )
        );

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable UUID id
    ) {
        accountService.delete(id);

        return ResponseEntity.noContent().build();
    }
}
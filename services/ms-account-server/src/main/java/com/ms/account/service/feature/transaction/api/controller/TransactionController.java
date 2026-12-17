package com.ms.account.service.feature.transaction.api.controller;

import com.ms.account.service.feature.transaction.api.dto.request.CreateTransactionRequest;
import com.ms.account.service.feature.transaction.api.dto.request.PatchTransactionRequest;
import com.ms.account.service.feature.transaction.api.dto.request.UpdateTransactionRequest;
import com.ms.account.service.feature.transaction.api.dto.response.TransactionResponse;
import com.ms.account.service.feature.transaction.api.mapper.TransactionApiMapper;
import com.ms.account.service.feature.transaction.application.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/movimientos")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;
    private final TransactionApiMapper mapper;

    @PostMapping
    public ResponseEntity<TransactionResponse> create(
            @Valid @RequestBody CreateTransactionRequest request
    ) {
        TransactionResponse response = mapper.toResponse(
                transactionService.create(
                        mapper.toCommand(request)
                )
        );

        URI location = URI.create(
                "/movimientos/" + response.id()
        );

        return ResponseEntity.created(location).body(response);
    }

    @GetMapping
    public ResponseEntity<List<TransactionResponse>> findAll(
            @RequestParam(required = false) UUID accountId
    ) {
        List<TransactionResponse> transactions =
                transactionService.findAll(accountId)
                        .stream()
                        .map(mapper::toResponse)
                        .toList();

        return ResponseEntity.ok(transactions);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TransactionResponse> findById(
            @PathVariable UUID id
    ) {
        TransactionResponse response = mapper.toResponse(
                transactionService.findById(id)
        );

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TransactionResponse> update(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateTransactionRequest request
    ) {
        TransactionResponse response = mapper.toResponse(
                transactionService.update(
                        id,
                        mapper.toCommand(request)
                )
        );

        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<TransactionResponse> patch(
            @PathVariable UUID id,
            @Valid @RequestBody PatchTransactionRequest request
    ) {
        TransactionResponse response = mapper.toResponse(
                transactionService.patch(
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
        transactionService.delete(id);

        return ResponseEntity.noContent().build();
    }
}
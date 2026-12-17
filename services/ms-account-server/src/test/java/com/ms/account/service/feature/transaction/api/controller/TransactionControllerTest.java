package com.ms.account.service.feature.transaction.api.controller;

import com.ms.account.service.feature.account.domain.exception.InsufficientBalanceException;
import com.ms.account.service.feature.transaction.api.mapper.TransactionApiMapper;
import com.ms.account.service.feature.transaction.application.dto.TransactionResult;
import com.ms.account.service.feature.transaction.application.dto.CreateTransactionCommand;
import com.ms.account.service.feature.transaction.application.service.TransactionService;
import com.ms.account.service.feature.transaction.domain.enums.TransactionType;
import com.ms.account.service.shared.api.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class TransactionControllerTest {

    private MockMvc mockMvc;
    private TransactionService transactionService;

    @BeforeEach
    void setUp() {
        transactionService = mock(TransactionService.class);
        mockMvc = MockMvcBuilders
                .standaloneSetup(new TransactionController(
                        transactionService, new TransactionApiMapper()))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void shouldCreateTransactionAndReturn201() throws Exception {
        UUID accountId = UUID.randomUUID();
        UUID id = UUID.randomUUID();
        TransactionResult result = new TransactionResult(
                id, accountId, Instant.parse("2026-12-17T12:00:00Z"),
                TransactionType.DEPOSIT, new BigDecimal("500.00"),
                new BigDecimal("1500.00"));
        when(transactionService.create(any(CreateTransactionCommand.class))).thenReturn(result);

        mockMvc.perform(post("/movimientos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "accountId":"%s",
                                  "transactionType":"DEPOSIT",
                                  "amount":500.00
                                }
                                """.formatted(accountId)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/movimientos/" + id))
                .andExpect(jsonPath("$.accountId").value(accountId.toString()))
                .andExpect(jsonPath("$.balance").value(1500.00));
    }

    @Test
    void shouldReturn400WithInsufficientBalanceMessage() throws Exception {
        UUID accountId = UUID.randomUUID();
        when(transactionService.create(any(CreateTransactionCommand.class)))
                .thenThrow(new InsufficientBalanceException());

        mockMvc.perform(post("/movimientos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "accountId":"%s",
                                  "transactionType":"WITHDRAWAL",
                                  "amount":-1500.00
                                }
                                """.formatted(accountId)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Saldo no disponible"));
    }

    @Test
    void shouldReturn400ForInvalidEnumeration() throws Exception {
        mockMvc.perform(post("/movimientos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "accountId":"00000000-0000-0000-0000-000000000000",
                                  "transactionType":"UNKNOWN",
                                  "amount":100.00
                                }
                                """))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(transactionService);
    }
}

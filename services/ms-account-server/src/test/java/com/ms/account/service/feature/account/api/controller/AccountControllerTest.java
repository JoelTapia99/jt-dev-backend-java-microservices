package com.ms.account.service.feature.account.api.controller;

import com.ms.account.service.feature.account.api.mapper.AccountApiMapper;
import com.ms.account.service.feature.account.application.dto.AccountResult;
import com.ms.account.service.feature.account.application.dto.CreateAccountCommand;
import com.ms.account.service.feature.account.application.exception.AccountNotFoundException;
import com.ms.account.service.feature.account.application.service.AccountService;
import com.ms.account.service.feature.account.domain.enums.AccountType;
import com.ms.account.service.shared.api.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AccountControllerTest {

    private MockMvc mockMvc;
    private AccountService accountService;

    @BeforeEach
    void setUp() {

        accountService = mock(AccountService.class);

        AccountController controller = new AccountController(
                accountService,
                new AccountApiMapper()
        );

        mockMvc = MockMvcBuilders
                .standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void shouldCreateAccountAndReturn201() throws Exception {

        UUID customerId = UUID.randomUUID();

        AccountResult result = createResult(customerId);

        when(accountService.create(any(CreateAccountCommand.class)))
                .thenReturn(result);

        String request = """
                {
                    "customerId": "%s",
                    "accountNumber": "478758",
                    "accountType": "SAVINGS",
                    "initialBalance": 1000.00,
                    "active": true
                }
                """.formatted(customerId);

        mockMvc.perform(
                        post("/cuentas")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(request)
                )
                .andExpect(status().isCreated())
                .andExpect(header().string(
                        "Location",
                        "/cuentas/" + result.id()
                ))
                .andExpect(jsonPath("$.id")
                        .value(result.id().toString()))
                .andExpect(jsonPath("$.customerId")
                        .value(customerId.toString()))
                .andExpect(jsonPath("$.accountNumber")
                        .value("478758"));

        verify(accountService)
                .create(any(CreateAccountCommand.class));
    }

    @Test
    void shouldFindAccountAndReturn200() throws Exception {

        AccountResult result = createResult(UUID.randomUUID());

        when(accountService.findById(result.id()))
                .thenReturn(result);

        mockMvc.perform(
                        get("/cuentas/{id}", result.id())
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id")
                        .value(result.id().toString()))
                .andExpect(jsonPath("$.active").value(true));
    }

    @Test
    void shouldReturn404WhenAccountDoesNotExist() throws Exception {

        UUID id = UUID.randomUUID();

        when(accountService.findById(id))
                .thenThrow(new AccountNotFoundException(id));

        mockMvc.perform(get("/cuentas/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void shouldDeleteAccountAndReturn204() throws Exception {

        UUID id = UUID.randomUUID();

        mockMvc.perform(delete("/cuentas/{id}", id))
                .andExpect(status().isNoContent());

        verify(accountService).delete(id);
    }

    private AccountResult createResult(UUID customerId) {

        return new AccountResult(
                UUID.randomUUID(),
                customerId,
                "478758",
                AccountType.SAVINGS,
                new BigDecimal("1000.00"),
                new BigDecimal("1000.00"),
                true
        );
    }
}
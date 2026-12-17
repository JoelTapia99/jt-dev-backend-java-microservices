package com.ms.account.service.feature.report.api.controller;

import com.ms.account.service.feature.report.application.dto.AccountStatementResult;
import com.ms.account.service.feature.report.application.service.ReportService;
import com.ms.account.service.feature.report.domain.exception.InvalidDateRangeException;
import com.ms.account.service.shared.api.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ReportControllerTest {

    private MockMvc mockMvc;
    private ReportService reportService;

    @BeforeEach
    void setUp() {
        reportService = mock(ReportService.class);
        mockMvc = MockMvcBuilders
                .standaloneSetup(new ReportController(reportService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void shouldGenerateReportAndReturn200() throws Exception {
        UUID customerId = UUID.randomUUID();
        AccountStatementResult result = new AccountStatementResult(
                customerId, "Jose", true,
                LocalDate.parse("2026-12-01"),
                LocalDate.parse("2026-12-17"), List.of());
        when(reportService.generateAccountStatement(customerId,
                "2026-12-01,2026-12-17")).thenReturn(result);

        mockMvc.perform(get("/reportes")
                        .param("customerId", customerId.toString())
                        .param("fecha", "2026-12-01,2026-12-17"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerId").value(customerId.toString()))
                .andExpect(jsonPath("$.accounts").isArray());
    }

    @Test
    void shouldReturn400ForInvalidDateRange() throws Exception {
        UUID customerId = UUID.randomUUID();
        when(reportService.generateAccountStatement(customerId,
                "2026-12-17,2026-12-01"))
                .thenThrow(new InvalidDateRangeException(
                        "La fecha inicial no puede ser posterior a la fecha final"));

        mockMvc.perform(get("/reportes")
                        .param("customerId", customerId.toString())
                        .param("fecha", "2026-12-17,2026-12-01"))
                .andExpect(status().isBadRequest());
    }
}

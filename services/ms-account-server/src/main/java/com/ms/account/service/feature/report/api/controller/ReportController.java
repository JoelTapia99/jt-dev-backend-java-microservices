package com.ms.account.service.feature.report.api.controller;

import com.ms.account.service.feature.report.application.dto.AccountStatementResult;
import com.ms.account.service.feature.report.application.service.ReportService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/reportes")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @GetMapping
    public ResponseEntity<AccountStatementResult> generate(
            @RequestParam("customerId") UUID customerId,
            @RequestParam("fecha") String fecha
    ) {

        AccountStatementResult result =
                reportService.generateAccountStatement(
                        customerId,
                        fecha
                );

        return ResponseEntity.ok(result);
    }
}
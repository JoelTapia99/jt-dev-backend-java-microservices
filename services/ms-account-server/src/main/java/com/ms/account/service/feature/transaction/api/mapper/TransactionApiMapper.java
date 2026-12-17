package com.ms.account.service.feature.transaction.api.mapper;

import com.ms.account.service.feature.transaction.api.dto.request.CreateTransactionRequest;
import com.ms.account.service.feature.transaction.api.dto.request.PatchTransactionRequest;
import com.ms.account.service.feature.transaction.api.dto.request.UpdateTransactionRequest;
import com.ms.account.service.feature.transaction.api.dto.response.TransactionResponse;
import com.ms.account.service.feature.transaction.application.dto.CreateTransactionCommand;
import com.ms.account.service.feature.transaction.application.dto.PatchTransactionCommand;
import com.ms.account.service.feature.transaction.application.dto.TransactionResult;
import com.ms.account.service.feature.transaction.application.dto.UpdateTransactionCommand;
import org.springframework.stereotype.Component;

@Component
public class TransactionApiMapper {

    public CreateTransactionCommand toCommand(
            CreateTransactionRequest request
    ) {
        return new CreateTransactionCommand(
                request.accountId(),
                request.transactionType(),
                request.amount()
        );
    }

    public UpdateTransactionCommand toCommand(
            UpdateTransactionRequest request
    ) {
        return new UpdateTransactionCommand(
                request.transactionType(),
                request.amount()
        );
    }

    public PatchTransactionCommand toCommand(
            PatchTransactionRequest request
    ) {
        return new PatchTransactionCommand(
                request.transactionType(),
                request.amount()
        );
    }

    public TransactionResponse toResponse(
            TransactionResult result
    ) {
        return new TransactionResponse(
                result.id(),
                result.accountId(),
                result.date(),
                result.transactionType(),
                result.amount(),
                result.balance()
        );
    }
}
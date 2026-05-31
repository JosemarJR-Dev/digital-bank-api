package com.example.digitalbank.transaction.dto;

import com.example.digitalbank.transaction.entity.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionResponse(
        Long id,
        Long accountId,
        TransactionType type,
        BigDecimal amount,
        String description,
        LocalDateTime createdAt,
        Long transferId
) {
}

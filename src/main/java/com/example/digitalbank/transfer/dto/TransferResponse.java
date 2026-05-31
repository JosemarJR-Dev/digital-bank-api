package com.example.digitalbank.transfer.dto;

import com.example.digitalbank.transfer.entity.TransferStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransferResponse(
        Long id,
        Long fromAccountId,
        Long toAccountId,
        BigDecimal amount,
        TransferStatus status,
        LocalDateTime createdAt
) {
}

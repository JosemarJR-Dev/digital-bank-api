package com.example.digitalbank.transfer.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record TransferRequest(
        @NotNull(message = "Conta de origem é obrigatória")
        Long fromAccountId,
        @NotNull(message = "Conta de destino é obrigatória")
        Long toAccountId,
        @NotNull(message = "Valor da transferência é obrigatório")
        @Positive(message = "Valor da transferência deve ser maior que zero")
        BigDecimal amount
) {
}

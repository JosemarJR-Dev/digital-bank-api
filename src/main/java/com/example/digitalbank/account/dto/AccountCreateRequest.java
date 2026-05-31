package com.example.digitalbank.account.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record AccountCreateRequest(
        @NotBlank(message = "Nome é obrigatório")
        String name,
        @NotNull(message = "Saldo inicial é obrigatório")
        @PositiveOrZero(message = "Saldo inicial não pode ser negativo")
        BigDecimal initialBalance
) {
}

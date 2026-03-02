package com.bank.accountservice.dto;

import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record TransactionRequest(

        @NotNull(message = "El monto es obligatorio")
        BigDecimal amount,      // positivo = depósito, negativo = retiro

        @NotNull(message = "El ID de la cuenta es obligatorio")
        Long accountId
) {
}

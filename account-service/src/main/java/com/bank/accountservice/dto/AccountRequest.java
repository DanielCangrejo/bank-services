package com.bank.accountservice.dto;

import com.bank.accountservice.entity.AccountType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record AccountRequest(

        @NotBlank(message = "El número de cuenta es obligatorio")
        String accountNumber,

        @NotNull(message = "El tipo de cuenta es obligatorio")
        AccountType accountType,

        @NotNull(message = "El saldo inicial es obligatorio")
        BigDecimal initialBalance,

        Boolean status,

        @NotNull(message = "El ID del cliente es obligatorio")
        Integer clientId
) {
}

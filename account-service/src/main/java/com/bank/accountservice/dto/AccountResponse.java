package com.bank.accountservice.dto;

import com.bank.accountservice.entity.AccountType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AccountResponse(

        Long id,
        String accountNumber,
        AccountType accountType,
        BigDecimal initialBalance,
        BigDecimal currentBalance,
        Boolean status,
        Integer clientId,
        LocalDateTime createdAt
) {
}

package com.bank.customerservice.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AccountDto(
        Long id,
        String accountNumber,
        String accountType,
        BigDecimal initialBalance,
        BigDecimal currentBalance,
        Boolean status,
        Integer clientId,
        LocalDateTime createdAt
) {}

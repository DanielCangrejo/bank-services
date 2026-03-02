package com.bank.accountservice.dto;

import com.bank.accountservice.entity.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionResponse(

        Long id,
        LocalDateTime transactionDate,
        TransactionType transactionType,
        BigDecimal amount,
        BigDecimal balanceBefore,
        BigDecimal balanceAfter,
        Long accountId,
        Boolean status
) {
}

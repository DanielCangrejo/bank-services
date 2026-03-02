package com.bank.accountservice.mapper;

import com.bank.accountservice.dto.TransactionRequest;
import com.bank.accountservice.dto.TransactionResponse;
import com.bank.accountservice.entity.Transaction;
import com.bank.accountservice.entity.TransactionType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class TransactionMapper {

    public Transaction toEntity(TransactionRequest request, TransactionType type,
                                BigDecimal balanceBefore, BigDecimal balanceAfter) {
        Transaction transaction = new Transaction();
        transaction.setTransactionType(type);
        transaction.setAmount(request.amount().abs());   // siempre positivo en BD
        transaction.setBalanceBefore(balanceBefore);
        transaction.setBalanceAfter(balanceAfter);
        transaction.setAccountId(request.accountId());
        transaction.setStatus(true);
        return transaction;
    }

    public TransactionResponse toResponse(Transaction transaction) {
        return new TransactionResponse(
                transaction.getId(),
                transaction.getTransactionDate(),
                transaction.getTransactionType(),
                transaction.getAmount(),
                transaction.getBalanceBefore(),
                transaction.getBalanceAfter(),
                transaction.getAccountId(),
                transaction.getStatus()
        );
    }
}

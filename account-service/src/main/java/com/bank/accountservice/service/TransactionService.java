package com.bank.accountservice.service;

import com.bank.accountservice.dto.TransactionRequest;
import com.bank.accountservice.dto.TransactionResponse;

import java.util.List;

public interface TransactionService {

    TransactionResponse create(TransactionRequest request);

    TransactionResponse findById(Long id);

    List<TransactionResponse> findByAccountId(Long accountId);

    List<TransactionResponse> findAll();

    TransactionResponse updateStatus(Long id, Boolean status);

    void delete(Long id);
}

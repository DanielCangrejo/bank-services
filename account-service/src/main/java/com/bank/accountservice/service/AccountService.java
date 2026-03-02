package com.bank.accountservice.service;

import com.bank.accountservice.dto.AccountRequest;
import com.bank.accountservice.dto.AccountResponse;

import java.util.List;

public interface AccountService {

    AccountResponse create(AccountRequest request);

    AccountResponse findById(Long id);

    AccountResponse findByAccountNumber(String accountNumber);

    List<AccountResponse> findByClientId(Integer clientId);

    List<AccountResponse> findAll();

    AccountResponse update(Long id, AccountRequest request);

    void delete(Long id);
}

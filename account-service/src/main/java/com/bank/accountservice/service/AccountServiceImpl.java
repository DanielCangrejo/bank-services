package com.bank.accountservice.service;

import com.bank.accountservice.client.CustomerServiceClient;
import com.bank.accountservice.dto.AccountRequest;
import com.bank.accountservice.dto.AccountResponse;
import com.bank.accountservice.entity.Account;
import com.bank.accountservice.exception.BusinessException;
import com.bank.accountservice.exception.ExternalServiceException;
import com.bank.accountservice.exception.ResourceNotFoundException;
import com.bank.accountservice.mapper.AccountMapper;
import com.bank.accountservice.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.CompletionException;

@Service
@RequiredArgsConstructor
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;
    private final AccountMapper accountMapper;
    private final CustomerServiceClient customerServiceClient;

    @Override
    @Transactional
    public AccountResponse create(AccountRequest request) {
        try {
            customerServiceClient.validateClientExists(request.clientId()).join();
        } catch (CompletionException e) {
            Throwable cause = e.getCause();
            if (cause instanceof ResourceNotFoundException rne) throw rne;
            throw new ExternalServiceException("Error al comunicarse con el servicio de clientes");
        }

        if (accountRepository.existsByAccountNumber(request.accountNumber())) {
            throw new BusinessException("Ya existe una cuenta con el número " + request.accountNumber());
        }
        return accountMapper.toResponse(accountRepository.save(accountMapper.toEntity(request)));
    }

    @Override
    @Transactional(readOnly = true)
    public AccountResponse findById(Long id) {
        return accountMapper.toResponse(getOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public AccountResponse findByAccountNumber(String accountNumber) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Cuenta no encontrada con número: " + accountNumber));
        return accountMapper.toResponse(account);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AccountResponse> findByClientId(Integer clientId) {
        return accountRepository.findByClientId(clientId)
                .stream()
                .map(accountMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AccountResponse> findAll() {
        return accountRepository.findAll()
                .stream()
                .map(accountMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public AccountResponse update(Long id, AccountRequest request) {
        Account account = getOrThrow(id);

        if (!account.getAccountNumber().equals(request.accountNumber())
                && accountRepository.existsByAccountNumber(request.accountNumber())) {
            throw new BusinessException("Ya existe una cuenta con el número " + request.accountNumber());
        }

        account.setAccountNumber(request.accountNumber());
        account.setAccountType(request.accountType());
        account.setInitialBalance(request.initialBalance());
        account.setStatus(request.status());
        account.setClientId(request.clientId());

        return accountMapper.toResponse(accountRepository.save(account));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        accountRepository.delete(getOrThrow(id));
    }

    private Account getOrThrow(Long id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cuenta no encontrada con id: " + id));
    }
}

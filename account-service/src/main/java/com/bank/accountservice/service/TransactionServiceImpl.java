package com.bank.accountservice.service;

import com.bank.accountservice.client.CustomerServiceClient;
import com.bank.accountservice.dto.TransactionRequest;
import com.bank.accountservice.dto.TransactionResponse;
import com.bank.accountservice.entity.Account;
import com.bank.accountservice.entity.Transaction;
import com.bank.accountservice.entity.TransactionType;
import com.bank.accountservice.exception.BusinessException;
import com.bank.accountservice.exception.ExternalServiceException;
import com.bank.accountservice.exception.ResourceNotFoundException;
import com.bank.accountservice.mapper.TransactionMapper;
import com.bank.accountservice.repository.AccountRepository;
import com.bank.accountservice.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.CompletionException;

@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;
    private final TransactionMapper transactionMapper;
    private final CustomerServiceClient customerServiceClient;

    @Override
    @Transactional
    public TransactionResponse create(TransactionRequest request) {
        Account account = accountRepository.findById(request.accountId())
                .orElseThrow(() -> new ResourceNotFoundException("Cuenta no encontrada con id: " + request.accountId()));

        try {
            customerServiceClient.validateClientExists(account.getClientId()).join();
        } catch (CompletionException e) {
            Throwable cause = e.getCause();
            if (cause instanceof ResourceNotFoundException rne) throw rne;
            throw new ExternalServiceException("Error al comunicarse con el servicio de clientes");
        }

        if (!account.getStatus()) {
            throw new BusinessException("La cuenta está inactiva y no puede recibir movimientos");
        }

        if (request.amount().compareTo(BigDecimal.ZERO) == 0) {
            throw new BusinessException("El monto no puede ser cero");
        }

        BigDecimal balanceBefore = account.getCurrentBalance();
        BigDecimal balanceAfter;
        TransactionType type;

        if (request.amount().compareTo(BigDecimal.ZERO) > 0) {
            // Valor positivo → depósito
            type = TransactionType.DEPOSITO;
            balanceAfter = balanceBefore.add(request.amount());

        } else {
            // Valor negativo → retiro
            type = TransactionType.RETIRO;
            BigDecimal withdrawal = request.amount().abs();

            if (balanceBefore.compareTo(withdrawal) < 0) {
                throw new BusinessException("Saldo no disponible");
            }
            balanceAfter = balanceBefore.subtract(withdrawal);
        }

        account.setCurrentBalance(balanceAfter);
        accountRepository.save(account);

        return transactionMapper.toResponse(
                transactionRepository.save(
                        transactionMapper.toEntity(request, type, balanceBefore, balanceAfter)
                )
        );
    }

    @Override
    @Transactional(readOnly = true)
    public TransactionResponse findById(Long id) {
        return transactionMapper.toResponse(getOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransactionResponse> findByAccountId(Long accountId) {
        if (!accountRepository.existsById(accountId)) {
            throw new ResourceNotFoundException("Cuenta no encontrada con id: " + accountId);
        }
        return transactionRepository.findByAccountId(accountId)
                .stream()
                .map(transactionMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransactionResponse> findAll() {
        return transactionRepository.findAll()
                .stream()
                .map(transactionMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public TransactionResponse updateStatus(Long id, Boolean status) {
        Transaction transaction = getOrThrow(id);
        transaction.setStatus(status);
        return transactionMapper.toResponse(transactionRepository.save(transaction));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        transactionRepository.delete(getOrThrow(id));
    }

    private Transaction getOrThrow(Long id) {
        return transactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transacción no encontrada con id: " + id));
    }
}

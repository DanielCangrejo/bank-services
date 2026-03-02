package com.bank.customerservice.client;

import com.bank.customerservice.dto.AccountDto;
import com.bank.customerservice.dto.TransactionDto;
import com.bank.customerservice.exception.ExternalServiceException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@Component
@RequiredArgsConstructor
public class AccountServiceClient {

    private final RestTemplate restTemplate;

    @Value("${account.service.url}")
    private String accountServiceUrl;

    @Async("accountExecutor")
    public CompletableFuture<List<AccountDto>> getAccountsByClientId(Integer clientId) {
        try {
            AccountDto[] accounts = restTemplate.getForObject(
                    accountServiceUrl + "/api/accounts/client/" + clientId, AccountDto[].class);
            return CompletableFuture.completedFuture(
                    accounts != null ? Arrays.asList(accounts) : List.of());
        } catch (Exception e) {
            throw new ExternalServiceException("Error al comunicarse con el servicio de cuentas");
        }
    }

    @Async("accountExecutor")
    public CompletableFuture<List<TransactionDto>> getTransactionsByAccountId(Long accountId) {
        try {
            TransactionDto[] transactions = restTemplate.getForObject(
                    accountServiceUrl + "/api/transactions/account/" + accountId, TransactionDto[].class);
            return CompletableFuture.completedFuture(
                    transactions != null ? Arrays.asList(transactions) : List.of());
        } catch (Exception e) {
            throw new ExternalServiceException("Error al comunicarse con el servicio de cuentas");
        }
    }
}

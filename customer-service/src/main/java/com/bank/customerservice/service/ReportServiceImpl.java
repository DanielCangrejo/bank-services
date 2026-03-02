package com.bank.customerservice.service;

import com.bank.customerservice.client.AccountServiceClient;
import com.bank.customerservice.dto.AccountDto;
import com.bank.customerservice.dto.ReportResponse;
import com.bank.customerservice.dto.TransactionDto;
import com.bank.customerservice.entity.Client;
import com.bank.customerservice.exception.ResourceNotFoundException;
import com.bank.customerservice.repository.ClientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private final ClientRepository clientRepository;
    private final AccountServiceClient accountServiceClient;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("d/M/yyyy");

    @Override
    public List<ReportResponse> generateAccountStatement(Integer clientId, LocalDate startDate, LocalDate endDate) {
        Client client = clientRepository.findById(clientId.longValue())
                .orElseThrow(() -> new ResourceNotFoundException("Client not found with id: " + clientId));

        CompletableFuture<List<AccountDto>> accountsFuture =
                accountServiceClient.getAccountsByClientId(clientId);

        List<AccountDto> accounts = accountsFuture.join();

        List<CompletableFuture<List<TransactionDto>>> transactionFutures = accounts.stream()
                .map(account -> accountServiceClient.getTransactionsByAccountId(account.id()))
                .toList();

        List<ReportResponse> report = new ArrayList<>();

        for (int i = 0; i < accounts.size(); i++) {
            AccountDto account = accounts.get(i);
            List<TransactionDto> transactions = transactionFutures.get(i).join();

            transactions.stream()
                    .filter(tx -> {
                        LocalDate txDate = tx.transactionDate().toLocalDate();
                        return !txDate.isBefore(startDate) && !txDate.isAfter(endDate);
                    })
                    .map(tx -> new ReportResponse(
                            tx.transactionDate().format(DATE_FORMATTER),
                            client.getName(),
                            account.accountNumber(),
                            capitalize(account.accountType()),
                            account.initialBalance(),
                            account.status(),
                            tx.amount(),
                            tx.balanceAfter()
                    ))
                    .forEach(report::add);
        }

        return report;
    }

    private String capitalize(String value) {
        if (value == null || value.isEmpty()) return value;
        return value.charAt(0) + value.substring(1).toLowerCase();
    }
}

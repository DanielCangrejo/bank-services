package com.bank.accountservice.controller;

import com.bank.accountservice.client.CustomerServiceClient;
import com.bank.accountservice.dto.TransactionRequest;
import com.bank.accountservice.entity.Account;
import com.bank.accountservice.entity.AccountType;
import com.bank.accountservice.entity.Transaction;
import com.bank.accountservice.entity.TransactionType;
import com.bank.accountservice.repository.AccountRepository;
import com.bank.accountservice.repository.TransactionRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.concurrent.CompletableFuture;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class TransactionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @MockitoBean
    private CustomerServiceClient customerServiceClient;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private Account activeAccount;
    private Transaction savedTransaction;

    @BeforeEach
    void setUp() {
        transactionRepository.deleteAll();
        accountRepository.deleteAll();

        when(customerServiceClient.validateClientExists(any()))
                .thenReturn(CompletableFuture.completedFuture(null));

        Account account = new Account();
        account.setAccountNumber("TEST-001");
        account.setAccountType(AccountType.AHORRO);
        account.setInitialBalance(new BigDecimal("2000.00"));
        account.setCurrentBalance(new BigDecimal("2000.00"));
        account.setStatus(true);
        account.setClientId(99);
        activeAccount = accountRepository.save(account);

        Transaction transaction = new Transaction();
        transaction.setTransactionType(TransactionType.DEPOSITO);
        transaction.setAmount(new BigDecimal("500.00"));
        transaction.setBalanceBefore(new BigDecimal("1500.00"));
        transaction.setBalanceAfter(new BigDecimal("2000.00"));
        transaction.setAccountId(activeAccount.getId());
        transaction.setStatus(true);
        savedTransaction = transactionRepository.save(transaction);
    }

    @AfterEach
    void tearDown() {
        transactionRepository.deleteAll();
        accountRepository.deleteAll();
    }

    // Post Tests

    @Test
    void create_positiveAmount_returnsDepositWith201() throws Exception {
        // monto positivo → depósito
        TransactionRequest request = new TransactionRequest(new BigDecimal("300.00"), activeAccount.getId());

        mockMvc.perform(post("/api/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.transactionType").value("DEPOSITO"))
                .andExpect(jsonPath("$.balanceBefore").value(2000.00))
                .andExpect(jsonPath("$.balanceAfter").value(2300.00));
    }

    @Test
    void create_negativeAmount_returnsWithdrawWith201() throws Exception {
        // monto negativo → retiro
        TransactionRequest request = new TransactionRequest(new BigDecimal("-500.00"), activeAccount.getId());

        mockMvc.perform(post("/api/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.transactionType").value("RETIRO"))
                .andExpect(jsonPath("$.balanceBefore").value(2000.00))
                .andExpect(jsonPath("$.balanceAfter").value(1500.00));
    }

    @Test
    void create_withdraw_insufficientBalance_returns409() throws Exception {
        TransactionRequest request = new TransactionRequest(new BigDecimal("-9999.00"), activeAccount.getId());

        mockMvc.perform(post("/api/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensaje").value("Saldo no disponible"));
    }

    @Test
    void create_nonExistingAccount_returns404() throws Exception {
        TransactionRequest request = new TransactionRequest(new BigDecimal("100.00"), 9999L);

        mockMvc.perform(post("/api/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    void create_inactiveAccount_returns409() throws Exception {
        Account inactiveAccount = new Account();
        inactiveAccount.setAccountNumber("INAC-001");
        inactiveAccount.setAccountType(AccountType.CORRIENTE);
        inactiveAccount.setInitialBalance(new BigDecimal("500.00"));
        inactiveAccount.setCurrentBalance(new BigDecimal("500.00"));
        inactiveAccount.setStatus(false);
        inactiveAccount.setClientId(99);
        inactiveAccount = accountRepository.save(inactiveAccount);

        TransactionRequest request = new TransactionRequest(new BigDecimal("100.00"), inactiveAccount.getId());

        mockMvc.perform(post("/api/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensaje").value(containsString("inactiva")));
    }

    @Test
    void create_zeroAmount_returns409() throws Exception {
        TransactionRequest request = new TransactionRequest(BigDecimal.ZERO, activeAccount.getId());

        mockMvc.perform(post("/api/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensaje").value(containsString("cero")));
    }

    @Test
    void create_missingFields_returns400() throws Exception {
        String invalidRequest = "{\"accountId\": 1}";  // falta amount

        mockMvc.perform(post("/api/transactions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidRequest))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores").exists());
    }

    // Get Tests

    @Test
    void findAll_returns200WithList() throws Exception {
        mockMvc.perform(get("/api/transactions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));
    }

    @Test
    void findById_existingId_returns200() throws Exception {
        mockMvc.perform(get("/api/transactions/{id}", savedTransaction.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(savedTransaction.getId()))
                .andExpect(jsonPath("$.transactionType").value("DEPOSITO"));
    }

    @Test
    void findById_nonExistingId_returns404() throws Exception {
        mockMvc.perform(get("/api/transactions/9999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void findByAccount_returns200WithList() throws Exception {
        mockMvc.perform(get("/api/transactions/account/{accountId}", activeAccount.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].accountId").value(activeAccount.getId()));
    }

    @Test
    void findByAccount_nonExistingAccount_returns404() throws Exception {
        mockMvc.perform(get("/api/transactions/account/9999"))
                .andExpect(status().isNotFound());
    }

    // Patch Tests

    @Test
    void updateStatus_deactivate_returns200() throws Exception {
        mockMvc.perform(patch("/api/transactions/{id}/status", savedTransaction.getId())
                        .param("status", "false"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(false));
    }

    @Test
    void updateStatus_nonExistingId_returns404() throws Exception {
        mockMvc.perform(patch("/api/transactions/9999/status")
                        .param("status", "true"))
                .andExpect(status().isNotFound());
    }

    // Delete Tests

    @Test
    void delete_existingId_returns204() throws Exception {
        mockMvc.perform(delete("/api/transactions/{id}", savedTransaction.getId()))
                .andExpect(status().isNoContent());
    }

    @Test
    void delete_nonExistingId_returns404() throws Exception {
        mockMvc.perform(delete("/api/transactions/9999"))
                .andExpect(status().isNotFound());
    }
}

package com.bank.accountservice.controller;

import com.bank.accountservice.client.CustomerServiceClient;
import com.bank.accountservice.dto.AccountRequest;
import com.bank.accountservice.entity.Account;
import com.bank.accountservice.entity.AccountType;
import com.bank.accountservice.repository.AccountRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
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
class AccountControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AccountRepository accountRepository;

    @MockitoBean
    private CustomerServiceClient customerServiceClient;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private Account savedAccount;

    @BeforeEach
    void setUp() {
        accountRepository.deleteAll();

        when(customerServiceClient.validateClientExists(any()))
                .thenReturn(CompletableFuture.completedFuture(null));

        Account account = new Account();
        account.setAccountNumber("999001");
        account.setAccountType(AccountType.AHORRO);
        account.setInitialBalance(new BigDecimal("1000.00"));
        account.setCurrentBalance(new BigDecimal("1000.00"));
        account.setStatus(true);
        account.setClientId(10);
        savedAccount = accountRepository.save(account);
    }

    @AfterEach
    void tearDown() {
        accountRepository.deleteAll();
    }

    // Post Tests

    @Test
    void create_validRequest_returns201() throws Exception {
        AccountRequest request = new AccountRequest("999002", AccountType.CORRIENTE, new BigDecimal("500.00"), true, 11);

        mockMvc.perform(post("/api/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accountNumber").value("999002"))
                .andExpect(jsonPath("$.accountType").value("CORRIENTE"))
                .andExpect(jsonPath("$.currentBalance").value(500.00));
    }

    @Test
    void create_duplicateNumber_returns409() throws Exception {
        AccountRequest request = new AccountRequest("999001", AccountType.AHORRO, new BigDecimal("200.00"), true, 10);

        mockMvc.perform(post("/api/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensaje").value(containsString("999001")));
    }

    @Test
    void create_missingFields_returns400() throws Exception {
        String invalidRequest = "{\"initialBalance\": 100, \"status\": true, \"clientId\": 1}";

        mockMvc.perform(post("/api/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidRequest))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores").exists());
    }

    // Get Tests

    @Test
    void findAll_returns200WithList() throws Exception {
        mockMvc.perform(get("/api/accounts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));
    }

    @Test
    void findById_existingId_returns200() throws Exception {
        mockMvc.perform(get("/api/accounts/{id}", savedAccount.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(savedAccount.getId()))
                .andExpect(jsonPath("$.accountNumber").value("999001"));
    }

    @Test
    void findById_nonExistingId_returns404() throws Exception {
        mockMvc.perform(get("/api/accounts/9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensaje").value(containsString("9999")));
    }

    @Test
    void findByAccountNumber_existingNumber_returns200() throws Exception {
        mockMvc.perform(get("/api/accounts/number/999001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountNumber").value("999001"));
    }

    @Test
    void findByAccountNumber_nonExistingNumber_returns404() throws Exception {
        mockMvc.perform(get("/api/accounts/number/000000"))
                .andExpect(status().isNotFound());
    }

    @Test
    void findByClient_returns200WithList() throws Exception {
        mockMvc.perform(get("/api/accounts/client/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].clientId").value(10));
    }

    // Put Tests

    @Test
    void update_existingId_returns200() throws Exception {
        AccountRequest request = new AccountRequest("999001", AccountType.CORRIENTE, new BigDecimal("1000.00"), false, 10);

        mockMvc.perform(put("/api/accounts/{id}", savedAccount.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountType").value("CORRIENTE"))
                .andExpect(jsonPath("$.status").value(false));
    }

    @Test
    void update_nonExistingId_returns404() throws Exception {
        AccountRequest request = new AccountRequest("999001", AccountType.AHORRO, new BigDecimal("1000.00"), true, 10);

        mockMvc.perform(put("/api/accounts/9999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    // Delete Tests

    @Test
    void delete_existingId_returns204() throws Exception {
        mockMvc.perform(delete("/api/accounts/{id}", savedAccount.getId()))
                .andExpect(status().isNoContent());
    }

    @Test
    void delete_nonExistingId_returns404() throws Exception {
        mockMvc.perform(delete("/api/accounts/9999"))
                .andExpect(status().isNotFound());
    }
}

package com.bank.customerservice.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

public record ReportResponse(
        @JsonProperty("Date") String date,
        @JsonProperty("Client") String client,
        @JsonProperty("Account Number") String accountNumber,
        @JsonProperty("Type") String type,
        @JsonProperty("Initial Balance") BigDecimal initialBalance,
        @JsonProperty("Status") Boolean status,
        @JsonProperty("Amount") BigDecimal amount,
        @JsonProperty("Available Balance") BigDecimal availableBalance
) {}

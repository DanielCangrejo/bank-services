package com.bank.customerservice.service;

import com.bank.customerservice.dto.ReportResponse;

import java.time.LocalDate;
import java.util.List;

public interface ReportService {

    List<ReportResponse> generateAccountStatement(Integer clientId, LocalDate startDate, LocalDate endDate);
}

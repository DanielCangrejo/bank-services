package com.bank.customerservice.controller;

import com.bank.customerservice.dto.ReportResponse;
import com.bank.customerservice.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/reports")
@RequiredArgsConstructor
@Tag(name = "Reports", description = "Estado de cuenta por cliente y rango de fechas")
public class ReportController {

    private final ReportService reportService;

    @GetMapping
    @Operation(summary = "Generar estado de cuenta", description = "Devuelve los movimientos de un cliente entre startDate y endDate (formato dd/MM/yyyy)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Reporte generado exitosamente"),
            @ApiResponse(responseCode = "404", description = "Cliente no encontrado con ese ID")
    })
    public ResponseEntity<List<ReportResponse>> getAccountStatement(
            @RequestParam Integer clientId,
            @RequestParam @DateTimeFormat(pattern = "dd/MM/yyyy") LocalDate startDate,
            @RequestParam @DateTimeFormat(pattern = "dd/MM/yyyy") LocalDate endDate
    ) {
        return ResponseEntity.ok(reportService.generateAccountStatement(clientId, startDate, endDate));
    }
}

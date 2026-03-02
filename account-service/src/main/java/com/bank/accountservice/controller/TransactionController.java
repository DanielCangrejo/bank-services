package com.bank.accountservice.controller;

import com.bank.accountservice.dto.TransactionRequest;
import com.bank.accountservice.dto.TransactionResponse;
import com.bank.accountservice.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
@Tag(name = "Transacciones", description = "Gestión de movimientos bancarios: depósitos y retiros")
public class TransactionController {

    private final TransactionService transactionService;

    @GetMapping
    @Operation(summary = "Listar todas las transacciones", description = "Devuelve el historial completo de movimientos")
    @ApiResponse(responseCode = "200", description = "Lista obtenida sin problemas")
    public ResponseEntity<List<TransactionResponse>> findAll() {
        return ResponseEntity.ok(transactionService.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar transacción por ID", description = "Busca una transacción específica por ID. Si no existe devuelve 404")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Transacción encontrada"),
            @ApiResponse(responseCode = "404", description = "Transacción no encontrada con ese ID")
    })
    public ResponseEntity<TransactionResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(transactionService.findById(id));
    }

    @GetMapping("/account/{accountId}")
    @Operation(summary = "Movimientos de una cuenta", description = "Devuelve todas las transacciones de una cuenta específica")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista obtenida sin problemas"),
            @ApiResponse(responseCode = "404", description = "Cuenta no encontrada con ese ID")
    })
    public ResponseEntity<List<TransactionResponse>> findByAccountId(@PathVariable Long accountId) {
        return ResponseEntity.ok(transactionService.findByAccountId(accountId));
    }

    @PostMapping
    @Operation(summary = "Registrar transacción", description = "Registra un depósito o retiro en una cuenta. El retiro se rechaza si el saldo no es suficiente")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Transacción registrada exitosamente"),
            @ApiResponse(responseCode = "400", description = "Datos enviados incorrectamente"),
            @ApiResponse(responseCode = "404", description = "Cuenta no encontrada con ese ID"),
            @ApiResponse(responseCode = "409", description = "Saldo insuficiente o cuenta inactiva")
    })
    public ResponseEntity<TransactionResponse> create(@Valid @RequestBody TransactionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(transactionService.create(request));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Actualizar estado de la transacción", description = "Activa o desactiva una transacción")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Estado actualizado correctamente"),
            @ApiResponse(responseCode = "404", description = "Transacción no encontrada con ese ID")
    })
    public ResponseEntity<TransactionResponse> updateStatus(@PathVariable Long id, @RequestParam Boolean status) {
        return ResponseEntity.ok(transactionService.updateStatus(id, status));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar transacción", description = "Elimina una transacción del sistema")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Transacción eliminada exitosamente"),
            @ApiResponse(responseCode = "404", description = "Transacción no encontrada con ese ID")
    })
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        transactionService.delete(id);
        return ResponseEntity.noContent().build();
    }
}

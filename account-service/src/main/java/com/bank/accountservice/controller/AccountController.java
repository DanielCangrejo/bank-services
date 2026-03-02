package com.bank.accountservice.controller;

import com.bank.accountservice.dto.AccountRequest;
import com.bank.accountservice.dto.AccountResponse;
import com.bank.accountservice.service.AccountService;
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
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
@Tag(name = "Cuentas", description = "Gestión de cuentas bancarias: crear, consultar, actualizar y eliminar")
public class AccountController {

    private final AccountService accountService;

    @GetMapping
    @Operation(summary = "Listar todas las cuentas", description = "Devuelve la lista completa de cuentas registradas")
    @ApiResponse(responseCode = "200", description = "Lista obtenida sin problemas")
    public ResponseEntity<List<AccountResponse>> findAll() {
        return ResponseEntity.ok(accountService.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar cuenta por ID", description = "Busca una cuenta específica por ID. Si no existe devuelve 404")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Cuenta encontrada"),
            @ApiResponse(responseCode = "404", description = "Cuenta no encontrada con ese ID")
    })
    public ResponseEntity<AccountResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(accountService.findById(id));
    }

    @GetMapping("/number/{accountNumber}")
    @Operation(summary = "Buscar por número de cuenta", description = "Busca una cuenta usando su número de cuenta")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Cuenta encontrada"),
            @ApiResponse(responseCode = "404", description = "Cuenta no encontrada con ese número")
    })
    public ResponseEntity<AccountResponse> findByAccountNumber(@PathVariable String accountNumber) {
        return ResponseEntity.ok(accountService.findByAccountNumber(accountNumber));
    }

    @GetMapping("/client/{clientId}")
    @Operation(summary = "Listar cuentas de un cliente", description = "Devuelve todas las cuentas asociadas a un cliente")
    @ApiResponse(responseCode = "200", description = "Lista obtenida sin problemas")
    public ResponseEntity<List<AccountResponse>> findByClientId(@PathVariable Integer clientId) {
        return ResponseEntity.ok(accountService.findByClientId(clientId));
    }

    @PostMapping
    @Operation(summary = "Crear cuenta", description = "Registra una nueva cuenta bancaria, el saldo actual se inicializa con el saldo inicial")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Cuenta creada exitosamente"),
            @ApiResponse(responseCode = "400", description = "Datos enviados incorrectamente"),
            @ApiResponse(responseCode = "409", description = "Ya existe una cuenta con ese número")
    })
    public ResponseEntity<AccountResponse> create(@Valid @RequestBody AccountRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(accountService.create(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar cuenta", description = "Actualiza los datos de una cuenta existente, se reemplazan todos los campos enviados")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Cuenta actualizada correctamente"),
            @ApiResponse(responseCode = "400", description = "Datos enviados incorrectamente"),
            @ApiResponse(responseCode = "404", description = "Cuenta no encontrada con ese ID"),
            @ApiResponse(responseCode = "409", description = "El número de cuenta ya está en uso")
    })
    public ResponseEntity<AccountResponse> update(@PathVariable Long id, @Valid @RequestBody AccountRequest request) {
        return ResponseEntity.ok(accountService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar cuenta", description = "Elimina una cuenta del sistema")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Cuenta eliminada exitosamente"),
            @ApiResponse(responseCode = "404", description = "Cuenta no encontrada con ese ID")
    })
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        accountService.delete(id);
        return ResponseEntity.noContent().build();
    }
}

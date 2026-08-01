package com.almerco.api_banco_lmz.controller;

import com.almerco.api_banco_lmz.dto.request.AccountRequest;
import com.almerco.api_banco_lmz.dto.response.AccountResponse;
import com.almerco.api_banco_lmz.service.AccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    @PostMapping
    public ResponseEntity<AccountResponse> crearCuenta(@Valid @RequestBody AccountRequest request) {
        AccountResponse nuevaCuenta = accountService.crearCuenta(request);
        return new ResponseEntity<>(nuevaCuenta, HttpStatus.CREATED);
    }

    @GetMapping("/user/{usuarioId}")
    public ResponseEntity<List<AccountResponse>> obtenerCuentasPorUsuario(@PathVariable Long usuarioId) {
        List<AccountResponse> cuentas = accountService.obtenerCuentasPorUsuario(usuarioId);
        return ResponseEntity.ok(cuentas);
    }

    @GetMapping("/{numeroCuenta}")
    public ResponseEntity<AccountResponse> obtenerPorNumeroCuenta(@PathVariable String numeroCuenta) {
        AccountResponse cuenta = accountService.obtenerPorNumeroCuenta(numeroCuenta);
        return ResponseEntity.ok(cuenta);
    }
}
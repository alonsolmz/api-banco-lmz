package com.almerco.api_banco_lmz.controller;

import com.almerco.api_banco_lmz.dto.AccountResponseDTO;
import com.almerco.api_banco_lmz.dto.CreateAccountDTO;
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
    public ResponseEntity<AccountResponseDTO> crearCuenta(@Valid @RequestBody CreateAccountDTO dto) {
        AccountResponseDTO nuevaCuenta = accountService.crearCuenta(dto);
        return new ResponseEntity<>(nuevaCuenta, HttpStatus.CREATED);
    }

    @GetMapping("/user/{usuarioId}")
    public ResponseEntity<List<AccountResponseDTO>> obtenerCuentasPorUsuario(@PathVariable Long usuarioId) {
        List<AccountResponseDTO> cuentas = accountService.obtenerCuentasPorUsuario(usuarioId);
        return ResponseEntity.ok(cuentas);
    }

    @GetMapping("/{numeroCuenta}")
    public ResponseEntity<AccountResponseDTO> obtenerPorNumeroCuenta(@PathVariable String numeroCuenta) {
        AccountResponseDTO cuenta = accountService.obtenerPorNumeroCuenta(numeroCuenta);
        return ResponseEntity.ok(cuenta);
    }
}
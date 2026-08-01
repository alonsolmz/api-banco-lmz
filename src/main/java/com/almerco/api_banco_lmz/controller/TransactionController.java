package com.almerco.api_banco_lmz.controller;

import com.almerco.api_banco_lmz.dto.request.TransactionRequest;
import com.almerco.api_banco_lmz.dto.response.FinancialReportResponse;
import com.almerco.api_banco_lmz.dto.response.TransactionResponse;
import com.almerco.api_banco_lmz.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    @PostMapping
    public ResponseEntity<TransactionResponse> realizarTransaccion(@Valid @RequestBody TransactionRequest request) {
        TransactionResponse respuesta = transactionService.procesarTransaccion(request);
        return new ResponseEntity<>(respuesta, HttpStatus.CREATED);
    }

    @GetMapping("/account/{cuentaId}")
    public ResponseEntity<List<TransactionResponse>> obtenerHistorial(@PathVariable Long cuentaId) {
        List<TransactionResponse> historial = transactionService.obtenerHistorialPorCuenta(cuentaId);
        return ResponseEntity.ok(historial);
    }

    @GetMapping("/reporte/{userId}")
    public ResponseEntity<FinancialReportResponse> obtenerReporteFinanciero(@PathVariable Long userId) {
        FinancialReportResponse reporte = transactionService.obtenerReporteFinanciero(userId);
        return ResponseEntity.ok(reporte);
    }
}
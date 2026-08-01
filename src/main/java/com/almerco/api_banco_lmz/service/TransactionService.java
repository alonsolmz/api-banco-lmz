package com.almerco.api_banco_lmz.service;

import com.almerco.api_banco_lmz.dto.request.TransactionRequest;
import com.almerco.api_banco_lmz.dto.response.FinancialReportResponse; // <-- Importante
import com.almerco.api_banco_lmz.dto.response.TransactionResponse;

import java.util.List;

public interface TransactionService {

    TransactionResponse procesarTransaccion(TransactionRequest request);

    List<TransactionResponse> obtenerHistorialPorCuenta(Long cuentaId);

    FinancialReportResponse obtenerReporteFinanciero(Long userId); // <-- Nuevo método
}
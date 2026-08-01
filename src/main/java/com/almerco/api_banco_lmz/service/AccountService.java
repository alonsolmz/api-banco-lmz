package com.almerco.api_banco_lmz.service;

import com.almerco.api_banco_lmz.dto.request.AccountRequest;
import com.almerco.api_banco_lmz.dto.response.AccountResponse;

import java.util.List;

public interface AccountService {

    AccountResponse crearCuenta(AccountRequest request);

    List<AccountResponse> obtenerCuentasPorUsuario(Long usuarioId);

    AccountResponse obtenerPorNumeroCuenta(String numeroCuenta);
}
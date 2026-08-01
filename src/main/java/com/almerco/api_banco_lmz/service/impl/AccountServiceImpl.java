package com.almerco.api_banco_lmz.service.impl;

import com.almerco.api_banco_lmz.dto.request.AccountRequest;
import com.almerco.api_banco_lmz.dto.response.AccountResponse;
import com.almerco.api_banco_lmz.dto.response.UserResponse;
import com.almerco.api_banco_lmz.model.Account;
import com.almerco.api_banco_lmz.model.User;
import com.almerco.api_banco_lmz.repository.AccountRepository;
import com.almerco.api_banco_lmz.repository.UserRepository;
import com.almerco.api_banco_lmz.service.AccountService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public AccountResponse crearCuenta(AccountRequest request) {
        User usuario = userRepository.findById(request.getUsuarioId())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado con ID: " + request.getUsuarioId()));

        String numeroCuentaGenerado = generarNumeroCuentaUnico();

        Account cuenta = Account.builder()
                .numeroCuenta(numeroCuentaGenerado)
                .saldo(request.getSaldoInicial())
                .tipoCuenta(request.getTipoCuenta())
                .usuario(usuario)
                .build();

        Account cuentaGuardada = accountRepository.save(cuenta);
        return mapToResponse(cuentaGuardada);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AccountResponse> obtenerCuentasPorUsuario(Long usuarioId) {
        if (!userRepository.existsById(usuarioId)) {
            throw new RuntimeException("Usuario no encontrado con ID: " + usuarioId);
        }
        return accountRepository.findByUsuarioId(usuarioId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public AccountResponse obtenerPorNumeroCuenta(String numeroCuenta) {
        Account cuenta = accountRepository.findByNumeroCuenta(numeroCuenta)
                .orElseThrow(() -> new RuntimeException("Cuenta bancaria no encontrada: " + numeroCuenta));
        return mapToResponse(cuenta);
    }

    private String generarNumeroCuentaUnico() {
        Random random = new Random();
        String numeroCuenta;
        do {
            long numero = 1000000000L + (long) (random.nextDouble() * 9000000000L);
            numeroCuenta = String.valueOf(numero);
        } while (accountRepository.existsByNumeroCuenta(numeroCuenta));
        return numeroCuenta;
    }

    private AccountResponse mapToResponse(Account account) {
        User user = account.getUsuario();
        UserResponse userResponse = new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole()
        );

        return AccountResponse.builder()
                .id(account.getId())
                .numeroCuenta(account.getNumeroCuenta())
                .saldo(account.getSaldo())
                .tipoCuenta(account.getTipoCuenta())
                .usuario(userResponse)
                .build();
    }
}

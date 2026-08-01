package com.almerco.api_banco_lmz.service;

import com.almerco.api_banco_lmz.dto.AccountResponseDTO;
import com.almerco.api_banco_lmz.dto.CreateAccountDTO;
import com.almerco.api_banco_lmz.model.Account;
import com.almerco.api_banco_lmz.model.User;
import com.almerco.api_banco_lmz.repository.AccountRepository;
import com.almerco.api_banco_lmz.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;
    private final UserRepository userRepository;

    @Transactional
    public AccountResponseDTO crearCuenta(CreateAccountDTO dto) {
        User usuario = userRepository.findById(dto.getUsuarioId())
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado con ID: " + dto.getUsuarioId()));

        String numeroCuentaGenerado = generarNumeroCuentaUnico();

        Account cuenta = Account.builder()
                .numeroCuenta(numeroCuentaGenerado)
                .saldo(dto.getSaldoInicial())
                .tipoCuenta(dto.getTipoCuenta())
                .usuario(usuario)
                .build();

        Account cuentaGuardada = accountRepository.save(cuenta);
        return mapToDTO(cuentaGuardada);
    }

    @Transactional(readOnly = true)
    public List<AccountResponseDTO> obtenerCuentasPorUsuario(Long usuarioId) {
        if (!userRepository.existsById(usuarioId)) {
            throw new RuntimeException("Usuario no encontrado con ID: " + usuarioId);
        }
        return accountRepository.findByUsuarioId(usuarioId)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public AccountResponseDTO obtenerPorNumeroCuenta(String numeroCuenta) {
        Account cuenta = accountRepository.findByNumeroCuenta(numeroCuenta)
                .orElseThrow(() -> new RuntimeException("Cuenta bancaria no encontrada: " + numeroCuenta));
        return mapToDTO(cuenta);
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

    private AccountResponseDTO mapToDTO(Account account) {
        return AccountResponseDTO.builder()
                .id(account.getId())
                .numeroCuenta(account.getNumeroCuenta())
                .saldo(account.getSaldo())
                .tipoCuenta(account.getTipoCuenta())
                .usuarioId(account.getUsuario().getId())
                .usuarioNombre(account.getUsuario().getName())
                .build();
    }
}

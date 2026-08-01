package com.almerco.api_banco_lmz.service.impl;

import com.almerco.api_banco_lmz.dto.request.TransactionRequest;
import com.almerco.api_banco_lmz.dto.response.FinancialReportResponse;
import com.almerco.api_banco_lmz.dto.response.TransactionResponse;
import com.almerco.api_banco_lmz.model.Account;
import com.almerco.api_banco_lmz.model.Transaction;
import com.almerco.api_banco_lmz.model.User;
import com.almerco.api_banco_lmz.model.enums.TransactionType;
import com.almerco.api_banco_lmz.repository.AccountRepository;
import com.almerco.api_banco_lmz.repository.TransactionRepository;
import com.almerco.api_banco_lmz.repository.UserRepository;
import com.almerco.api_banco_lmz.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;
    private final UserRepository userRepository; // <-- Inyección que faltaba

    @Override
    @Transactional
    public TransactionResponse procesarTransaccion(TransactionRequest request) {
        TransactionType tipo = request.getTypeTransaction();

        switch (tipo) {
            case TRANSFERENCIA:
                return realizarTransferencia(request);
            case DEPOSITO:
                return realizarDeposito(request);
            case RETIRO:
                return realizarRetiro(request);
            default:
                throw new IllegalArgumentException("Tipo de transacción no soportado");
        }
    }

    private TransactionResponse realizarTransferencia(TransactionRequest request) {
        if (request.getNumeroCuentaOrigen() == null || request.getNumeroCuentaDestino() == null) {
            throw new IllegalArgumentException("Se requieren cuentas de origen y destino para la transferencia.");
        }

        if (request.getNumeroCuentaOrigen().equals(request.getNumeroCuentaDestino())) {
            throw new IllegalArgumentException("No se puede transferir a la misma cuenta.");
        }

        Account origen = accountRepository.findByNumeroCuenta(request.getNumeroCuentaOrigen())
                .orElseThrow(() -> new RuntimeException("Cuenta de origen no encontrada: " + request.getNumeroCuentaOrigen()));

        Account destino = accountRepository.findByNumeroCuenta(request.getNumeroCuentaDestino())
                .orElseThrow(() -> new RuntimeException("Cuenta de destino no encontrada: " + request.getNumeroCuentaDestino()));

        if (origen.getSaldo().compareTo(request.getMonto()) < 0) {
            throw new IllegalArgumentException("Saldo insuficiente en la cuenta de origen.");
        }

        origen.setSaldo(origen.getSaldo().subtract(request.getMonto()));
        destino.setSaldo(destino.getSaldo().add(request.getMonto()));

        accountRepository.save(origen);
        accountRepository.save(destino);

        Transaction transaccion = Transaction.builder()
                .monto(request.getMonto())
                .tipo(TransactionType.TRANSFERENCIA)
                .fechaHora(LocalDateTime.now())
                .cuentaOrigen(origen)
                .cuentaDestino(destino)
                .build();

        return mapToResponse(transactionRepository.save(transaccion));
    }

    private TransactionResponse realizarDeposito(TransactionRequest request) {
        if (request.getNumeroCuentaDestino() == null) {
            throw new IllegalArgumentException("Se requiere la cuenta de destino para el depósito.");
        }

        Account destino = accountRepository.findByNumeroCuenta(request.getNumeroCuentaDestino())
                .orElseThrow(() -> new RuntimeException("Cuenta no encontrada: " + request.getNumeroCuentaDestino()));

        destino.setSaldo(destino.getSaldo().add(request.getMonto()));
        accountRepository.save(destino);

        Transaction transaccion = Transaction.builder()
                .monto(request.getMonto())
                .tipo(TransactionType.DEPOSITO)
                .fechaHora(LocalDateTime.now())
                .cuentaDestino(destino)
                .build();

        return mapToResponse(transactionRepository.save(transaccion));
    }

    private TransactionResponse realizarRetiro(TransactionRequest request) {
        if (request.getNumeroCuentaOrigen() == null) {
            throw new IllegalArgumentException("Se requiere la cuenta de origen para el retiro.");
        }

        Account origen = accountRepository.findByNumeroCuenta(request.getNumeroCuentaOrigen())
                .orElseThrow(() -> new RuntimeException("Cuenta no encontrada: " + request.getNumeroCuentaOrigen()));

        if (origen.getSaldo().compareTo(request.getMonto()) < 0) {
            throw new IllegalArgumentException("Saldo insuficiente.");
        }

        origen.setSaldo(origen.getSaldo().subtract(request.getMonto()));
        accountRepository.save(origen);

        Transaction transaccion = Transaction.builder()
                .monto(request.getMonto())
                .tipo(TransactionType.RETIRO)
                .fechaHora(LocalDateTime.now())
                .cuentaOrigen(origen)
                .build();

        return mapToResponse(transactionRepository.save(transaccion));
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransactionResponse> obtenerHistorialPorCuenta(Long cuentaId) {
        return transactionRepository.findByCuentaOrigen_IdOrCuentaDestino_Id(cuentaId, cuentaId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public FinancialReportResponse obtenerReporteFinanciero(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado con ID: " + userId));

        BigDecimal saldoTotal = accountRepository.sumSaldoTotalByUserId(userId);
        Long totalCuentas = accountRepository.countByUserId(userId);

        BigDecimal totalDepositos = transactionRepository.sumDepositosByUserId(userId);
        BigDecimal totalRetiros = transactionRepository.sumRetirosByUserId(userId);
        BigDecimal totalTransferencias = transactionRepository.sumTransferenciasEnviadasByUserId(userId);

        return FinancialReportResponse.builder()
                .userId(user.getId())
                .nombreUsuario(user.getName())
                .emailUsuario(user.getEmail())
                .cantidadCuentas(totalCuentas)
                .saldoTotalCuentas(saldoTotal)
                .totalDepositos(totalDepositos)
                .totalRetiros(totalRetiros)
                .totalTransferenciasEnviadas(totalTransferencias)
                .build();
    }

    private TransactionResponse mapToResponse(Transaction t) {
        return TransactionResponse.builder()
                .id(t.getId())
                .monto(t.getMonto())
                .tipo(t.getTipo())
                .fechaHora(t.getFechaHora())
                .numeroCuentaOrigen(t.getCuentaOrigen() != null ? t.getCuentaOrigen().getNumeroCuenta() : null)
                .numeroCuentaDestino(t.getCuentaDestino() != null ? t.getCuentaDestino().getNumeroCuenta() : null)
                .build();
    }
}
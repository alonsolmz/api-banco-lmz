package com.almerco.api_banco_lmz.service.impl;

import com.almerco.api_banco_lmz.dto.request.TransactionRequest;
import com.almerco.api_banco_lmz.dto.response.FinancialReportResponse;
import com.almerco.api_banco_lmz.dto.response.TransactionResponse;
import com.almerco.api_banco_lmz.model.Account;
import com.almerco.api_banco_lmz.model.Transaction;
import com.almerco.api_banco_lmz.model.User;
import com.almerco.api_banco_lmz.model.enums.AccountType;
import com.almerco.api_banco_lmz.model.enums.TransactionType;
import com.almerco.api_banco_lmz.repository.AccountRepository;
import com.almerco.api_banco_lmz.repository.TransactionRepository;
import com.almerco.api_banco_lmz.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceImplTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private TransactionServiceImpl transactionService;

    private User usuarioBase;
    private Account cuentaOrigen;
    private Account cuentaDestino;

    @BeforeEach
    void setUp() {
        usuarioBase = new User();
        usuarioBase.setId(1L);
        usuarioBase.setName("Jeferson Almerco");
        usuarioBase.setEmail("jeferson@almerco.com");

        cuentaOrigen = new Account();
        cuentaOrigen.setId(1L);
        cuentaOrigen.setNumeroCuenta("1000000001");
        cuentaOrigen.setSaldo(new BigDecimal("500.00"));
        cuentaOrigen.setTipoCuenta(AccountType.AHORROS);
        cuentaOrigen.setUsuario(usuarioBase);

        cuentaDestino = new Account();
        cuentaDestino.setId(2L);
        cuentaDestino.setNumeroCuenta("1000000002");
        cuentaDestino.setSaldo(new BigDecimal("100.00"));
        cuentaDestino.setTipoCuenta(AccountType.CORRIENTE);
        cuentaDestino.setUsuario(usuarioBase);
    }

    @Test
    @DisplayName("Debe realizar una transferencia exitosamente entre dos cuentas")
    void realizarTransferencia_Exito() {

        TransactionRequest request = new TransactionRequest();
        request.setNumeroCuentaOrigen("1000000001");
        request.setNumeroCuentaDestino("1000000002");
        request.setMonto(new BigDecimal("150.00"));
        request.setTypeTransaction(TransactionType.TRANSFERENCIA);

        Transaction transactionGuardada = new Transaction();
        transactionGuardada.setId(10L);
        transactionGuardada.setMonto(new BigDecimal("150.00"));
        transactionGuardada.setTipo(TransactionType.TRANSFERENCIA);
        transactionGuardada.setCuentaOrigen(cuentaOrigen);
        transactionGuardada.setCuentaDestino(cuentaDestino);

        when(accountRepository.findByNumeroCuenta("1000000001")).thenReturn(Optional.of(cuentaOrigen));
        when(accountRepository.findByNumeroCuenta("1000000002")).thenReturn(Optional.of(cuentaDestino));
        when(transactionRepository.save(any(Transaction.class))).thenReturn(transactionGuardada);

        TransactionResponse response = transactionService.procesarTransaccion(request);

        assertNotNull(response);
        assertEquals(new BigDecimal("350.00"), cuentaOrigen.getSaldo()); // 500 - 150
        assertEquals(new BigDecimal("250.00"), cuentaDestino.getSaldo()); // 100 + 150

        verify(accountRepository, times(1)).save(cuentaOrigen);
        verify(accountRepository, times(1)).save(cuentaDestino);
        verify(transactionRepository, times(1)).save(any(Transaction.class));
    }

    @Test
    @DisplayName("Debe lanzar excepción si la cuenta de origen no tiene saldo suficiente")
    void realizarTransferencia_SaldoInsuficiente() {

        TransactionRequest request = new TransactionRequest();
        request.setNumeroCuentaOrigen("1000000001");
        request.setNumeroCuentaDestino("1000000002");
        request.setMonto(new BigDecimal("600.00"));
        request.setTypeTransaction(TransactionType.TRANSFERENCIA);

        when(accountRepository.findByNumeroCuenta("1000000001")).thenReturn(Optional.of(cuentaOrigen));
        when(accountRepository.findByNumeroCuenta("1000000002")).thenReturn(Optional.of(cuentaDestino));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            transactionService.procesarTransaccion(request);
        });

        assertTrue(exception.getMessage().contains("Saldo insuficiente")
                || exception.getMessage().contains("insuficiente"));

        verify(accountRepository, never()).save(any(Account.class));
        verify(transactionRepository, never()).save(any(Transaction.class));
    }

    @Test
    @DisplayName("Debe lanzar excepción si la cuenta de origen no existe")
    void realizarTransferencia_CuentaOrigenNoEncontrada() {

        TransactionRequest request = new TransactionRequest();
        request.setNumeroCuentaOrigen("9999999999");
        request.setNumeroCuentaDestino("1000000002");
        request.setMonto(new BigDecimal("100.00"));
        request.setTypeTransaction(TransactionType.TRANSFERENCIA);

        when(accountRepository.findByNumeroCuenta("9999999999")).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> {
            transactionService.procesarTransaccion(request);
        });

        verify(transactionRepository, never()).save(any(Transaction.class));
    }

    // ==========================================
    // PRUEBAS DE REPORTE FINANCIERO
    // ==========================================

    @Test
    @DisplayName("Debe obtener el reporte financiero consolidado del usuario exitosamente")
    void obtenerReporteFinanciero_Exito() {
        Long userId = 1L;

        when(userRepository.findById(userId)).thenReturn(Optional.of(usuarioBase));
        when(accountRepository.sumSaldoTotalByUserId(userId)).thenReturn(new BigDecimal("600.00"));
        when(accountRepository.countByUserId(userId)).thenReturn(2L);

        when(transactionRepository.sumDepositosByUserId(userId)).thenReturn(new BigDecimal("300.00"));
        when(transactionRepository.sumRetirosByUserId(userId)).thenReturn(new BigDecimal("50.00"));
        when(transactionRepository.sumTransferenciasEnviadasByUserId(userId)).thenReturn(new BigDecimal("150.00"));

        FinancialReportResponse reporte = transactionService.obtenerReporteFinanciero(userId);

        assertNotNull(reporte);
        assertEquals(userId, reporte.getUserId());
        assertEquals("Jeferson Almerco", reporte.getNombreUsuario());
        assertEquals("jeferson@almerco.com", reporte.getEmailUsuario());
        assertEquals(2L, reporte.getCantidadCuentas());
        assertEquals(new BigDecimal("600.00"), reporte.getSaldoTotalCuentas());
        assertEquals(new BigDecimal("300.00"), reporte.getTotalDepositos());
        assertEquals(new BigDecimal("50.00"), reporte.getTotalRetiros());
        assertEquals(new BigDecimal("150.00"), reporte.getTotalTransferenciasEnviadas());

        verify(userRepository, times(1)).findById(userId);
        verify(accountRepository, times(1)).sumSaldoTotalByUserId(userId);
        verify(accountRepository, times(1)).countByUserId(userId);
        verify(transactionRepository, times(1)).sumDepositosByUserId(userId);
        verify(transactionRepository, times(1)).sumRetirosByUserId(userId);
        verify(transactionRepository, times(1)).sumTransferenciasEnviadasByUserId(userId);
    }

    @Test
    @DisplayName("Debe lanzar excepción al generar reporte si el usuario no existe")
    void obtenerReporteFinanciero_UsuarioNoEncontrado() {
        Long userIdInexistente = 99L;

        when(userRepository.findById(userIdInexistente)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            transactionService.obtenerReporteFinanciero(userIdInexistente);
        });

        assertTrue(exception.getMessage().contains("Usuario no encontrado con ID: 99"));
        verify(accountRepository, never()).sumSaldoTotalByUserId(anyLong());
        verify(transactionRepository, never()).sumDepositosByUserId(anyLong());
    }
}
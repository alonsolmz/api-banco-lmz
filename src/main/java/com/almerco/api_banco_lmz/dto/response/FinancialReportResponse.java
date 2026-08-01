package com.almerco.api_banco_lmz.dto.response;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FinancialReportResponse {

    private Long userId;
    private String nombreUsuario;
    private String emailUsuario;
    private Long cantidadCuentas;
    private BigDecimal saldoTotalCuentas;
    private BigDecimal totalDepositos;
    private BigDecimal totalRetiros;
    private BigDecimal totalTransferenciasEnviadas;
}
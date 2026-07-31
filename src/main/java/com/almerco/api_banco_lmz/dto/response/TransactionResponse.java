package com.almerco.api_banco_lmz.dto.response;

import com.almerco.api_banco_lmz.model.enums.TransactionType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TransactionResponse {
    private Long id;
    private BigDecimal monto;
    private TransactionType tipoTransaction;
    private LocalDateTime fechaHora;
    private String numeroCuentaOrigen;
    private String numeroCuentaDestino;
}

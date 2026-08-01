package com.almerco.api_banco_lmz.dto.response;

import com.almerco.api_banco_lmz.model.enums.TransactionType;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransactionResponse {

    private Long id;
    private BigDecimal monto;
    private TransactionType tipo;
    private LocalDateTime fechaHora;
    private String numeroCuentaOrigen;
    private String numeroCuentaDestino;
}
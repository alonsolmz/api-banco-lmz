package com.almerco.api_banco_lmz.dto.request;


import com.almerco.api_banco_lmz.model.enums.TransactionType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TransactionRequest {

    private String numeroCuentaOrigen;


    private String numeroCuentaDestino;

    @Positive(message = "El numero debe ser positivo.")
    @NotNull(message = "El monto no puede ser nulo.")
    private BigDecimal monto;

    @NotNull(message = "El tipo de transacción es obligatorio")
    private TransactionType typeTransaction;
}

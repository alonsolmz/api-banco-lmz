package com.almerco.api_banco_lmz.model;

import com.almerco.api_banco_lmz.model.enums.TransactionType;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "transacciones")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private BigDecimal monto;

    private TransactionType tipo;

    private LocalDateTime fechaHora;

    @ManyToOne(optional = true)
    @JoinColumn(name = "cuenta_origen", nullable = true)
    private Account cuentaOrigen;

    @ManyToOne(optional = true)
    @JoinColumn(name = "cuenta_destino", nullable = true)
    private Account cuentaDestino;

}

package com.almerco.api_banco_lmz.model;

import com.almerco.api_banco_lmz.model.enums.AccountType;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;


@Getter
@Setter
@Entity
@Table(name = "cuentas")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Account {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String numeroCuenta;

    private BigDecimal saldo;

    @Enumerated(EnumType.STRING)
    private AccountType tipoCuenta;

    @ManyToOne
    @JoinColumn(name = "usuario_id")
    private User usuario;

}

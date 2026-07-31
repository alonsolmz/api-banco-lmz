package com.almerco.api_banco_lmz.dto.response;

import com.almerco.api_banco_lmz.model.enums.AccountType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AccountResponse {
    private Long id;
    private String numeroCuenta;
    private BigDecimal saldo;
    private AccountType tipoCuenta;
    private UserResponse usuario;
}

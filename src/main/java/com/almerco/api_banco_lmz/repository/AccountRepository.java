package com.almerco.api_banco_lmz.repository;

import com.almerco.api_banco_lmz.model.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {

    List<Account> findByUsuarioId(Long usuarioId);

    Optional<Account> findByNumeroCuenta(String numeroCuenta);

    boolean existsByNumeroCuenta(String numeroCuenta);

    @Query("SELECT COALESCE(SUM(a.saldo), 0) FROM Account a WHERE a.user.id = :userId")
    BigDecimal sumSaldoTotalByUserId(@Param("userId") Long userId);

    Long countByUserId(Long userId);
}
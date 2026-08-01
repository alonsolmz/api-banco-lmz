package com.almerco.api_banco_lmz.repository;

import com.almerco.api_banco_lmz.model.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {

    List<Account> findByUsuarioId(Long usuarioId);

    Optional<Account> findByNumeroCuenta(String numeroCuenta);

    boolean existsByNumeroCuenta(String numeroCuenta);
}
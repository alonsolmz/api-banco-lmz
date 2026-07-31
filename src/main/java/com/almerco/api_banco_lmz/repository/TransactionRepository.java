package com.almerco.api_banco_lmz.repository;

import com.almerco.api_banco_lmz.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findByCuentaOrigenIdorCuentaDestinoId(Long cuentaOrigenId, Long cuentaDestino);
}

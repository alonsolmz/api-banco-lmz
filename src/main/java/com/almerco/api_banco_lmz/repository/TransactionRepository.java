package com.almerco.api_banco_lmz.repository;

import com.almerco.api_banco_lmz.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findByCuentaOrigen_IdOrCuentaDestino_Id(Long origenId, Long destinoId);


    @Query("SELECT COALESCE(SUM(t.monto), 0) FROM Transaction t " +
            "WHERE t.cuentaDestino.user.id = :userId " +
            "AND t.tipo = com.almerco.api_banco_lmz.model.enums.TransactionType.DEPOSITO")
    BigDecimal sumDepositosByUserId(@Param("userId") Long userId);


    @Query("SELECT COALESCE(SUM(t.monto), 0) FROM Transaction t " +
            "WHERE t.cuentaOrigen.user.id = :userId " +
            "AND t.tipo = com.almerco.api_banco_lmz.model.enums.TransactionType.RETIRO")
    BigDecimal sumRetirosByUserId(@Param("userId") Long userId);


    @Query("SELECT COALESCE(SUM(t.monto), 0) FROM Transaction t " +
            "WHERE t.cuentaOrigen.user.id = :userId " +
            "AND t.tipo = com.almerco.api_banco_lmz.model.enums.TransactionType.TRANSFERENCIA")
    BigDecimal sumTransferenciasEnviadasByUserId(@Param("userId") Long userId);
}
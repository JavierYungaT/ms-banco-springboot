package com.banco.cuentas.repository;


import com.banco.cuentas.domain.entity.Movimiento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MovimientoRepository extends JpaRepository<Movimiento, Long> {

    // Movimientos de una cuenta en un rango de fechas
    @Query("""
        SELECT m FROM Movimiento m
        WHERE m.cuenta.clienteId = :clienteId
        AND m.fecha BETWEEN :fechaInicio AND :fechaFin
        ORDER BY m.fecha DESC
    """)
    List<Movimiento> findByClienteIdAndFechaBetween(
            @Param("clienteId") Long clienteId,
            @Param("fechaInicio") LocalDateTime fechaInicio,
            @Param("fechaFin") LocalDateTime fechaFin
    );
}
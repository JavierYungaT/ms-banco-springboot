package com.banco.cuentas.domain.entity;


import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "movimiento")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Movimiento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime fecha;

    // "DEPOSITO" o "RETIRO"
    @Column(name = "tipo_movimiento", nullable = false)
    private String tipoMovimiento;

    // Valor del movimiento: positivo = depósito, negativo = retiro
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal valor;

    // Saldo resultante después del movimiento
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal saldo;

    // Relación con la cuenta
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cuenta_id", nullable = false)
    private Cuenta cuenta;

    @PrePersist
    public void prePersist() {
        if (this.fecha == null) {
            this.fecha = LocalDateTime.now();
        }
    }
}
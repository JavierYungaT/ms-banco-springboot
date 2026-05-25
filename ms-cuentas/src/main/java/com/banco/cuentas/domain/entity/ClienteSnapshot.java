package com.banco.cuentas.domain.entity;

import jakarta.persistence.*;
import lombok.*;


@Entity
@Table(name = "cliente_snapshot")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClienteSnapshot {

    @Id
    private Long clienteId;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false)
    private String identificacion;

    @Column(nullable = false)
    private Boolean estado;
}
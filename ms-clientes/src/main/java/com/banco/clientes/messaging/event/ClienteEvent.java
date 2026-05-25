package com.banco.clientes.messaging.event;

import lombok.*;
import java.io.Serializable;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClienteEvent implements Serializable {

    private Long clienteId;
    private String nombre;
    private String identificacion;
    private Boolean estado;
    private EventType eventType;

    public enum EventType {
        CREADO,
        ACTUALIZADO,
        ELIMINADO
    }
}
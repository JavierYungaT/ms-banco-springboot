package com.banco.cuentas.messaging.subscriber;


import com.banco.cuentas.domain.entity.ClienteSnapshot;
import com.banco.cuentas.messaging.event.ClienteEvent;
import com.banco.cuentas.repository.ClienteSnapshotRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ClienteEventSubscriber {

    private final ClienteSnapshotRepository clienteSnapshotRepository;

    @RabbitListener(queues = "${app.rabbitmq.queue.cliente-eventos}")
    public void handleClienteEvent(ClienteEvent event) {
        log.info("Evento recibido: {} para clienteId: {}",
                event.getEventType(), event.getClienteId());

        switch (event.getEventType()) {
            case CREADO -> crearSnapshot(event);
            case ACTUALIZADO -> actualizarSnapshot(event);
            case ELIMINADO -> eliminarSnapshot(event);
            default -> log.warn("Tipo de evento desconocido: {}", event.getEventType());
        }
    }

    private void crearSnapshot(ClienteEvent event) {
        ClienteSnapshot snapshot = ClienteSnapshot.builder()
                .clienteId(event.getClienteId())
                .nombre(event.getNombre())
                .identificacion(event.getIdentificacion())
                .estado(event.getEstado())
                .build();
        clienteSnapshotRepository.save(snapshot);
        log.info("Snapshot creado para clienteId: {}", event.getClienteId());
    }

    private void actualizarSnapshot(ClienteEvent event) {
        clienteSnapshotRepository.findById(event.getClienteId())
                .ifPresentOrElse(snapshot -> {
                    snapshot.setNombre(event.getNombre());
                    snapshot.setIdentificacion(event.getIdentificacion());
                    snapshot.setEstado(event.getEstado());
                    clienteSnapshotRepository.save(snapshot);
                    log.info("Snapshot actualizado para clienteId: {}", event.getClienteId());
                }, () -> {
                    // Si no existe, lo creamos (idempotencia)
                    crearSnapshot(event);
                });
    }

    private void eliminarSnapshot(ClienteEvent event) {
        clienteSnapshotRepository.findById(event.getClienteId())
                .ifPresent(snapshot -> {
                    snapshot.setEstado(false); // Soft delete
                    clienteSnapshotRepository.save(snapshot);
                    log.info("Snapshot desactivado para clienteId: {}", event.getClienteId());
                });
    }
}
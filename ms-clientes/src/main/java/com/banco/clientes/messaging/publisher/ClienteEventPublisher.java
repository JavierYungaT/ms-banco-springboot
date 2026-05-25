package com.banco.clientes.messaging.publisher;

import com.banco.clientes.messaging.event.ClienteEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ClienteEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    @Value("${app.rabbitmq.exchange}")
    private String exchange;

    @Value("${app.rabbitmq.routing-key.cliente-creado}")
    private String clienteCreadoRoutingKey;

    @Value("${app.rabbitmq.routing-key.cliente-actualizado}")
    private String clienteActualizadoRoutingKey;

    @Value("${app.rabbitmq.routing-key.cliente-eliminado}")
    private String clienteEliminadoRoutingKey;

    public void publicarClienteCreado(ClienteEvent event) {
        log.info("Publicando evento CREADO para clienteId: {}", event.getClienteId());
        rabbitTemplate.convertAndSend(exchange, clienteCreadoRoutingKey, event);
    }

    public void publicarClienteActualizado(ClienteEvent event) {
        log.info("Publicando evento ACTUALIZADO para clienteId: {}", event.getClienteId());
        rabbitTemplate.convertAndSend(exchange, clienteActualizadoRoutingKey, event);
    }

    public void publicarClienteEliminado(ClienteEvent event) {
        log.info("Publicando evento ELIMINADO para clienteId: {}", event.getClienteId());
        rabbitTemplate.convertAndSend(exchange, clienteEliminadoRoutingKey, event);
    }
}
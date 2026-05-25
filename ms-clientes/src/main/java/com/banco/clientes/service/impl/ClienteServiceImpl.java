package com.banco.clientes.service.impl;


import com.banco.clientes.domain.entity.Cliente;
import com.banco.clientes.dto.ClienteRequestDto;
import com.banco.clientes.dto.ClienteResponseDto;
import com.banco.clientes.exception.ClienteNotFoundException;
import com.banco.clientes.exception.RecursoYaExisteException;
import com.banco.clientes.messaging.event.ClienteEvent;
import com.banco.clientes.messaging.publisher.ClienteEventPublisher;
import com.banco.clientes.repository.ClienteRepository;
import com.banco.clientes.service.ClienteService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ClienteServiceImpl implements ClienteService {

    private final ClienteRepository clienteRepository;
    private final ClienteEventPublisher eventPublisher;

    @Override
    @Transactional
    public ClienteResponseDto crear(ClienteRequestDto dto) {
        log.info("Creando cliente con identificacion: {}", dto.getIdentificacion());

        // Validar que no exista un cliente con la misma identificación
        if (clienteRepository.existsByIdentificacion(dto.getIdentificacion())) {
            throw new RecursoYaExisteException(
                    "Ya existe un cliente con la identificación: " + dto.getIdentificacion()
            );
        }

        Cliente cliente = toEntity(dto);
        cliente.setEstado(true); // activo por defecto al crear
        Cliente guardado = clienteRepository.save(cliente);

        // Publicar evento a RabbitMQ para que ms-cuentas actualice su snapshot
        eventPublisher.publicarClienteCreado(toEvent(guardado, ClienteEvent.EventType.CREADO));

        log.info("Cliente creado exitosamente con id: {}", guardado.getClienteId());
        return toDto(guardado);
    }

    @Override
    @Transactional(readOnly = true)
    public ClienteResponseDto obtenerPorId(Long id) {
        log.info("Buscando cliente con id: {}", id);
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new ClienteNotFoundException(id));
        return toDto(cliente);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClienteResponseDto> obtenerTodos() {
        log.info("Obteniendo todos los clientes");
        return clienteRepository.findAll()
                .stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    @Transactional
    public ClienteResponseDto actualizar(Long id, ClienteRequestDto dto) {
        log.info("Actualizando cliente con id: {}", id);

        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new ClienteNotFoundException(id));

        // Verificar si la nueva identificación ya la tiene otro cliente
        if (!cliente.getIdentificacion().equals(dto.getIdentificacion()) &&
                clienteRepository.existsByIdentificacion(dto.getIdentificacion())) {
            throw new RecursoYaExisteException(
                    "Ya existe un cliente con la identificación: " + dto.getIdentificacion()
            );
        }

        // Actualizar campos
        cliente.setNombre(dto.getNombre());
        cliente.setGenero(dto.getGenero());
        cliente.setEdad(dto.getEdad());
        cliente.setIdentificacion(dto.getIdentificacion());
        cliente.setDireccion(dto.getDireccion());
        cliente.setTelefono(dto.getTelefono());
        cliente.setContrasena(dto.getContrasena());

        Cliente actualizado = clienteRepository.save(cliente);

        // Notificar a ms-cuentas del cambio
        eventPublisher.publicarClienteActualizado(
                toEvent(actualizado, ClienteEvent.EventType.ACTUALIZADO)
        );

        log.info("Cliente actualizado exitosamente con id: {}", actualizado.getClienteId());
        return toDto(actualizado);
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        log.info("Eliminando cliente con id: {}", id);

        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new ClienteNotFoundException(id));

        clienteRepository.delete(cliente);

        // Notificar a ms-cuentas para que actualice el estado del snapshot
        eventPublisher.publicarClienteEliminado(
                toEvent(cliente, ClienteEvent.EventType.ELIMINADO)
        );

        log.info("Cliente eliminado exitosamente con id: {}", id);
    }

    // Mappers manuales

    private Cliente toEntity(ClienteRequestDto dto) {
        return Cliente.builder()
                .nombre(dto.getNombre())
                .genero(dto.getGenero())
                .edad(dto.getEdad())
                .identificacion(dto.getIdentificacion())
                .direccion(dto.getDireccion())
                .telefono(dto.getTelefono())
                .contrasena(dto.getContrasena())
                .build();
    }

    private ClienteResponseDto toDto(Cliente cliente) {
        return ClienteResponseDto.builder()
                .clienteId(cliente.getClienteId())
                .nombre(cliente.getNombre())
                .genero(cliente.getGenero())
                .edad(cliente.getEdad())
                .identificacion(cliente.getIdentificacion())
                .direccion(cliente.getDireccion())
                .telefono(cliente.getTelefono())
                .estado(cliente.getEstado())
                .build();
    }

    private ClienteEvent toEvent(Cliente cliente, ClienteEvent.EventType eventType) {
        return ClienteEvent.builder()
                .clienteId(cliente.getClienteId())
                .nombre(cliente.getNombre())
                .identificacion(cliente.getIdentificacion())
                .estado(cliente.getEstado())
                .eventType(eventType)
                .build();
    }
}
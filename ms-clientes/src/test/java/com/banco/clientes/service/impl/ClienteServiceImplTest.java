package com.banco.clientes.service.impl;


import com.banco.clientes.domain.entity.Cliente;
import com.banco.clientes.dto.ClienteRequestDto;
import com.banco.clientes.dto.ClienteResponseDto;
import com.banco.clientes.exception.ClienteNotFoundException;
import com.banco.clientes.exception.RecursoYaExisteException;
import com.banco.clientes.messaging.event.ClienteEvent;
import com.banco.clientes.messaging.publisher.ClienteEventPublisher;
import com.banco.clientes.repository.ClienteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

// @ExtendWith → integra Mockito
@ExtendWith(MockitoExtension.class)
@DisplayName("Tests unitarios - ClienteServiceImpl")
class ClienteServiceImplTest {


    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private ClienteEventPublisher eventPublisher;

    @InjectMocks
    private ClienteServiceImpl clienteService;

    private Cliente clienteMock;
    private ClienteRequestDto requestDto;

    // Se ejecuta antes de CADA test
    @BeforeEach
    void setUp() {
        clienteMock = Cliente.builder()
                .clienteId(1L)
                .nombre("Jose Lema")
                .genero("Masculino")
                .edad(30)
                .identificacion("1234567890")
                .direccion("Otavalo sn y principal")
                .telefono("098254785")
                .contrasena("1234")
                .estado(true)
                .build();

        requestDto = ClienteRequestDto.builder()
                .nombre("Jose Lema")
                .genero("Masculino")
                .edad(30)
                .identificacion("1234567890")
                .direccion("Otavalo sn y principal")
                .telefono("098254785")
                .contrasena("1234")
                .build();
    }

    //TEST 1: Crear cliente exitosamente

    @Test
    @DisplayName("Debe crear un cliente exitosamente y publicar evento")
    void debeCrearClienteExitosamente() {

        when(clienteRepository.existsByIdentificacion(anyString()))
                .thenReturn(false);
        when(clienteRepository.save(any(Cliente.class)))
                .thenReturn(clienteMock);
        doNothing().when(eventPublisher)
                .publicarClienteCreado(any(ClienteEvent.class));


        ClienteResponseDto resultado = clienteService.crear(requestDto);

        assertThat(resultado).isNotNull();
        assertThat(resultado.getClienteId()).isEqualTo(1L);
        assertThat(resultado.getNombre()).isEqualTo("Jose Lema");
        assertThat(resultado.getEstado()).isTrue();

        // Verificar que el publisher fue llamado exactamente 1 vez
        verify(eventPublisher, times(1))
                .publicarClienteCreado(any(ClienteEvent.class));
        // Verificar que el repo fue llamado exactamente 1 vez
        verify(clienteRepository, times(1))
                .save(any(Cliente.class));
    }

    // TEST 2: No crear cliente con identificación duplicada

    @Test
    @DisplayName("Debe lanzar excepción cuando la identificación ya existe")
    void debeLanzarExcepcionSiIdentificacionYaExiste() {
        // ARRANGE
        when(clienteRepository.existsByIdentificacion(anyString()))
                .thenReturn(true); // simulamos que ya existe

        // ACT & ASSERT
        assertThatThrownBy(() -> clienteService.crear(requestDto))
                .isInstanceOf(RecursoYaExisteException.class)
                .hasMessageContaining("1234567890");


        verify(clienteRepository, never()).save(any());
        verify(eventPublisher, never()).publicarClienteCreado(any());
    }

    // TEST 3: Obtener cliente por ID exitosamente

    @Test
    @DisplayName("Debe retornar cliente cuando el ID existe")
    void debeRetornarClientePorId() {
        // ARRANGE
        when(clienteRepository.findById(1L))
                .thenReturn(Optional.of(clienteMock));

        // ACT
        ClienteResponseDto resultado = clienteService.obtenerPorId(1L);

        // ASSERT
        assertThat(resultado).isNotNull();
        assertThat(resultado.getClienteId()).isEqualTo(1L);
        assertThat(resultado.getNombre()).isEqualTo("Jose Lema");

        verify(clienteRepository, times(1)).findById(1L);
    }

    // TEST 4: Lanzar excepción si el cliente no existe

    @Test
    @DisplayName("Debe lanzar ClienteNotFoundException si el ID no existe")
    void debeLanzarExcepcionSiClienteNoExiste() {
        // ARRANGE
        when(clienteRepository.findById(99L))
                .thenReturn(Optional.empty());

        // ACT & ASSERT
        assertThatThrownBy(() -> clienteService.obtenerPorId(99L))
                .isInstanceOf(ClienteNotFoundException.class)
                .hasMessageContaining("99");

        verify(clienteRepository, times(1)).findById(99L);
    }

    // TEST 5: Obtener todos los clientes

    @Test
    @DisplayName("Debe retornar lista de todos los clientes")
    void debeRetornarTodosLosClientes() {
        // ARRANGE
        Cliente cliente2 = Cliente.builder()
                .clienteId(2L)
                .nombre("Marianela Montalvo")
                .genero("Femenino")
                .edad(28)
                .identificacion("0987654321")
                .direccion("Amazonas y NNUU")
                .telefono("097548965")
                .contrasena("5678")
                .estado(true)
                .build();

        when(clienteRepository.findAll())
                .thenReturn(List.of(clienteMock, cliente2));

        // ACT
        List<ClienteResponseDto> resultado = clienteService.obtenerTodos();

        // ASSERT
        assertThat(resultado).hasSize(2);
        assertThat(resultado.get(0).getNombre()).isEqualTo("Jose Lema");
        assertThat(resultado.get(1).getNombre()).isEqualTo("Marianela Montalvo");
    }

    // TEST 6: Eliminar cliente exitosamente

    @Test
    @DisplayName("Debe eliminar cliente y publicar evento ELIMINADO")
    void debeEliminarClienteExitosamente() {
        // ARRANGE
        when(clienteRepository.findById(1L))
                .thenReturn(Optional.of(clienteMock));
        doNothing().when(clienteRepository).delete(any(Cliente.class));
        doNothing().when(eventPublisher)
                .publicarClienteEliminado(any(ClienteEvent.class));

        // ACT
        clienteService.eliminar(1L);

        // ASSERT
        verify(clienteRepository, times(1)).delete(clienteMock);
        verify(eventPublisher, times(1))
                .publicarClienteEliminado(any(ClienteEvent.class));
    }
}

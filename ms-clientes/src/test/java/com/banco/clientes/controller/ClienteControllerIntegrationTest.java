package com.banco.clientes.controller;

import com.banco.clientes.dto.ClienteRequestDto;
import com.banco.clientes.messaging.publisher.ClienteEventPublisher;
import com.banco.clientes.repository.ClienteRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// @SpringBootTest → levanta el contexto completo de Spring
// @AutoConfigureMockMvc → configura MockMvc automáticamente
// @ActiveProfiles("test") → usa application-test.yml con H2
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DisplayName("Tests de integración - ClienteController")
class ClienteControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ClienteRepository clienteRepository;

    @MockBean
    private ClienteEventPublisher eventPublisher;

    @BeforeEach
    void setUp() {

        clienteRepository.deleteAll();
        doNothing().when(eventPublisher).publicarClienteCreado(any());
        doNothing().when(eventPublisher).publicarClienteActualizado(any());
        doNothing().when(eventPublisher).publicarClienteEliminado(any());
    }

    // TEST 1: POST /api/clientes

    @Test
    @DisplayName("POST /clientes → debe crear cliente y retornar 201")
    void debeCrearClienteYRetornar201() throws Exception {
        ClienteRequestDto dto = ClienteRequestDto.builder()
                .nombre("Jose Lema")
                .genero("Masculino")
                .edad(30)
                .identificacion("1234567890")
                .direccion("Otavalo sn y principal")
                .telefono("098254785")
                .contrasena("1234")
                .build();

        mockMvc.perform(post("/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.clienteId").isNotEmpty())
                .andExpect(jsonPath("$.nombre").value("Jose Lema"))
                .andExpect(jsonPath("$.estado").value(true))
                // Verificar que la contraseña NO se retorna
                .andExpect(jsonPath("$.contrasena").doesNotExist());
    }

    // TEST 2: POST con datos inválidos

    @Test
    @DisplayName("POST /clientes con nombre vacío → debe retornar 400")
    void debeRetornar400SiNombreEsVacio() throws Exception {
        ClienteRequestDto dto = ClienteRequestDto.builder()
                .nombre("") // inválido
                .genero("Masculino")
                .edad(30)
                .identificacion("1234567890")
                .direccion("Otavalo sn y principal")
                .telefono("098254785")
                .contrasena("1234")
                .build();

        mockMvc.perform(post("/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje").exists());
    }

    //TEST 3: GET /api/clientes/{id} no existente

    @Test
    @DisplayName("GET /clientes/999 → debe retornar 404")
    void debeRetornar404SiClienteNoExiste() throws Exception {
        mockMvc.perform(get("/clientes/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensaje").value("Cliente no encontrado con id: 999"));
    }

    // TEST 4: GET /api/clientes - lista vacía

    @Test
    @DisplayName("GET /clientes → debe retornar lista vacía si no hay clientes")
    void debeRetornarListaVacia() throws Exception {
        mockMvc.perform(get("/clientes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
    }

    // TEST 5: Flujo completo CRUD

    @Test
    @DisplayName("Flujo completo: Crear → Buscar → Actualizar → Eliminar")
    void debeEjecutarFlujoCrudCompleto() throws Exception {
        // 1. CREAR
        ClienteRequestDto dto = ClienteRequestDto.builder()
                .nombre("Marianela Montalvo")
                .genero("Femenino")
                .edad(28)
                .identificacion("0987654321")
                .direccion("Amazonas y NNUU")
                .telefono("097548965")
                .contrasena("5678")
                .build();

        String response = mockMvc.perform(post("/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        Long clienteId = objectMapper.readTree(response)
                .get("clienteId").asLong();

        // 2. BUSCAR
        mockMvc.perform(get("/clientes/" + clienteId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Marianela Montalvo"));

        // 3. ACTUALIZAR
        dto.setNombre("Marianela Montalvo Updated");
        mockMvc.perform(put("/clientes/" + clienteId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Marianela Montalvo Updated"));

        // 4. ELIMINAR
        mockMvc.perform(delete("/clientes/" + clienteId))
                .andExpect(status().isNoContent());

        // 5. VERIFICAR que ya no existe
        mockMvc.perform(get("/clientes/" + clienteId))
                .andExpect(status().isNotFound());
    }
}
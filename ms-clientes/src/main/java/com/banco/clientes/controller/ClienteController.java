package com.banco.clientes.controller;


import com.banco.clientes.dto.ClienteRequestDto;
import com.banco.clientes.dto.ClienteResponseDto;
import com.banco.clientes.service.ClienteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/clientes")
@RequiredArgsConstructor
public class ClienteController {

    private final ClienteService clienteService;

    // POST /api/clientes
    @PostMapping
    public ResponseEntity<ClienteResponseDto> crear(
            @Valid @RequestBody ClienteRequestDto dto) {
        log.info("POST /clientes - Crear cliente");
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(clienteService.crear(dto));
    }

    // GET /api/clientes
    @GetMapping
    public ResponseEntity<List<ClienteResponseDto>> obtenerTodos() {
        log.info("GET /clientes - Obtener todos");
        return ResponseEntity.ok(clienteService.obtenerTodos());
    }

    // GET /api/clientes/{id}
    @GetMapping("/{id}")
    public ResponseEntity<ClienteResponseDto> obtenerPorId(@PathVariable Long id) {
        log.info("GET /clientes/{} - Obtener por id", id);
        return ResponseEntity.ok(clienteService.obtenerPorId(id));
    }

    // PUT /api/clientes/{id}
    @PutMapping("/{id}")
    public ResponseEntity<ClienteResponseDto> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody ClienteRequestDto dto) {
        log.info("PUT /clientes/{} - Actualizar cliente", id);
        return ResponseEntity.ok(clienteService.actualizar(id, dto));
    }

    // DELETE /api/clientes/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        log.info("DELETE /clientes/{} - Eliminar cliente", id);
        clienteService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}

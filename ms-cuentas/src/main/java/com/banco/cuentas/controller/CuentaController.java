package com.banco.cuentas.controller;

import com.banco.cuentas.dto.CuentaRequestDto;
import com.banco.cuentas.dto.CuentaResponseDto;
import com.banco.cuentas.service.CuentaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/cuentas")
@RequiredArgsConstructor
public class CuentaController {

    private final CuentaService cuentaService;

    @PostMapping
    public ResponseEntity<CuentaResponseDto> crear(
            @Valid @RequestBody CuentaRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(cuentaService.crear(dto));
    }

    @GetMapping
    public ResponseEntity<List<CuentaResponseDto>> obtenerTodos() {
        return ResponseEntity.ok(cuentaService.obtenerTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CuentaResponseDto> obtenerPorId(@PathVariable Long id) {
        return ResponseEntity.ok(cuentaService.obtenerPorId(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CuentaResponseDto> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody CuentaRequestDto dto) {
        return ResponseEntity.ok(cuentaService.actualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        cuentaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
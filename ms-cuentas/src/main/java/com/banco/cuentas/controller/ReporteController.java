package com.banco.cuentas.controller;


import com.banco.cuentas.dto.ReporteDto;
import com.banco.cuentas.service.ReporteService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/reportes")
@RequiredArgsConstructor
public class ReporteController {

    private final ReporteService reporteService;

    // GET /api/reportes?fechaInicio=2022-01-01T00:00:00&fechaFin=2022-12-31T23:59:59&clienteId=1
    @GetMapping
    public ResponseEntity<List<ReporteDto>> generarReporte(
            @RequestParam Long clienteId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime fechaInicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime fechaFin) {

        log.info("GET /reportes - clienteId: {}, desde: {}, hasta: {}",
                clienteId, fechaInicio, fechaFin);

        return ResponseEntity.ok(
                reporteService.generarReporte(clienteId, fechaInicio, fechaFin)
        );
    }
}
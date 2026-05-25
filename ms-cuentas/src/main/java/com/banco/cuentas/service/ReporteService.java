package com.banco.cuentas.service;

import com.banco.cuentas.dto.ReporteDto;
import java.time.LocalDateTime;
import java.util.List;

public interface ReporteService {
    List<ReporteDto> generarReporte(
            Long clienteId,
            LocalDateTime fechaInicio,
            LocalDateTime fechaFin
    );
}
package com.banco.cuentas.service;


import com.banco.cuentas.dto.MovimientoRequestDto;
import com.banco.cuentas.dto.MovimientoResponseDto;

import java.util.List;

public interface MovimientoService {
    MovimientoResponseDto registrar(MovimientoRequestDto dto);
    MovimientoResponseDto obtenerPorId(Long id);
    List<MovimientoResponseDto> obtenerTodos();
    void eliminar(Long id);
}
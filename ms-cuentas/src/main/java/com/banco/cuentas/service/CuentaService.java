package com.banco.cuentas.service;

import com.banco.cuentas.dto.CuentaRequestDto;
import com.banco.cuentas.dto.CuentaResponseDto;

import java.util.List;

public interface CuentaService {
    CuentaResponseDto crear(CuentaRequestDto dto);
    CuentaResponseDto obtenerPorId(Long id);
    List<CuentaResponseDto> obtenerTodos();
    CuentaResponseDto actualizar(Long id, CuentaRequestDto dto);
    void eliminar(Long id);
}
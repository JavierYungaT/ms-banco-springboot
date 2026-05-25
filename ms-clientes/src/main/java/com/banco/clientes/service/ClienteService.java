package com.banco.clientes.service;

import com.banco.clientes.dto.ClienteRequestDto;
import com.banco.clientes.dto.ClienteResponseDto;

import java.util.List;


public interface ClienteService {
    ClienteResponseDto crear(ClienteRequestDto dto);
    ClienteResponseDto obtenerPorId(Long id);
    List<ClienteResponseDto> obtenerTodos();
    ClienteResponseDto actualizar(Long id, ClienteRequestDto dto);
    void eliminar(Long id);
}
package com.banco.cuentas.service.impl;


import com.banco.cuentas.domain.entity.Cuenta;
import com.banco.cuentas.dto.CuentaRequestDto;
import com.banco.cuentas.dto.CuentaResponseDto;
import com.banco.cuentas.exception.ClienteSnapshotNotFoundException;
import com.banco.cuentas.exception.CuentaNotFoundException;
import com.banco.cuentas.repository.ClienteSnapshotRepository;
import com.banco.cuentas.repository.CuentaRepository;
import com.banco.cuentas.service.CuentaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CuentaServiceImpl implements CuentaService {

    private final CuentaRepository cuentaRepository;
    private final ClienteSnapshotRepository clienteSnapshotRepository;

    @Override
    @Transactional
    public CuentaResponseDto crear(CuentaRequestDto dto) {
        log.info("Creando cuenta: {}", dto.getNumeroCuenta());

        // Validar que el cliente exista en el snapshot
        if (!clienteSnapshotRepository.existsById(dto.getClienteId())) {
            throw new ClienteSnapshotNotFoundException(dto.getClienteId());
        }

        Cuenta cuenta = Cuenta.builder()
                .numeroCuenta(dto.getNumeroCuenta())
                .tipoCuenta(dto.getTipoCuenta())
                .saldoInicial(dto.getSaldoInicial())
                .clienteId(dto.getClienteId())
                .estado(true)
                .build();

        return toDto(cuentaRepository.save(cuenta));
    }

    @Override
    @Transactional(readOnly = true)
    public CuentaResponseDto obtenerPorId(Long id) {
        return toDto(cuentaRepository.findById(id)
                .orElseThrow(() -> new CuentaNotFoundException(id)));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CuentaResponseDto> obtenerTodos() {
        return cuentaRepository.findAll().stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    @Transactional
    public CuentaResponseDto actualizar(Long id, CuentaRequestDto dto) {
        Cuenta cuenta = cuentaRepository.findById(id)
                .orElseThrow(() -> new CuentaNotFoundException(id));

        cuenta.setNumeroCuenta(dto.getNumeroCuenta());
        cuenta.setTipoCuenta(dto.getTipoCuenta());
        cuenta.setSaldoInicial(dto.getSaldoInicial());
        cuenta.setClienteId(dto.getClienteId());

        return toDto(cuentaRepository.save(cuenta));
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        Cuenta cuenta = cuentaRepository.findById(id)
                .orElseThrow(() -> new CuentaNotFoundException(id));
        cuentaRepository.delete(cuenta);
    }

    private CuentaResponseDto toDto(Cuenta cuenta) {
        return CuentaResponseDto.builder()
                .id(cuenta.getId())
                .numeroCuenta(cuenta.getNumeroCuenta())
                .tipoCuenta(cuenta.getTipoCuenta())
                .saldoInicial(cuenta.getSaldoInicial())
                .saldoDisponible(cuenta.getSaldoDisponible())
                .estado(cuenta.getEstado())
                .clienteId(cuenta.getClienteId())
                .build();
    }
}
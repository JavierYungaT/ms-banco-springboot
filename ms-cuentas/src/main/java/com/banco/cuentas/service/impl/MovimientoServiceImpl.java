package com.banco.cuentas.service.impl;


import com.banco.cuentas.domain.entity.Cuenta;
import com.banco.cuentas.domain.entity.Movimiento;
import com.banco.cuentas.dto.MovimientoRequestDto;
import com.banco.cuentas.dto.MovimientoResponseDto;
import com.banco.cuentas.exception.CuentaNotFoundException;
import com.banco.cuentas.exception.MovimientoNotFoundException;
import com.banco.cuentas.exception.SaldoInsuficienteException;
import com.banco.cuentas.repository.CuentaRepository;
import com.banco.cuentas.repository.MovimientoRepository;
import com.banco.cuentas.service.MovimientoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class MovimientoServiceImpl implements MovimientoService {

    private final MovimientoRepository movimientoRepository;
    private final CuentaRepository cuentaRepository;

    @Override
    @Transactional
    public MovimientoResponseDto registrar(MovimientoRequestDto dto) {
        log.info("Registrando movimiento en cuenta: {}", dto.getNumeroCuenta());

        Cuenta cuenta = cuentaRepository.findByNumeroCuenta(dto.getNumeroCuenta())
                .orElseThrow(() -> new CuentaNotFoundException(dto.getNumeroCuenta()));

        BigDecimal nuevoSaldo = calcularNuevoSaldo(cuenta, dto);

        // Actualizar saldo disponible en la cuenta
        cuenta.setSaldoDisponible(nuevoSaldo);
        cuentaRepository.save(cuenta);

        // Registrar el movimiento con el saldo resultante
        Movimiento movimiento = Movimiento.builder()
                .fecha(LocalDateTime.now())
                .tipoMovimiento(dto.getTipoMovimiento())
                .valor(dto.getTipoMovimiento().equals("RETIRO")
                        ? dto.getValor().negate()  // retiro → valor negativo
                        : dto.getValor())           // depósito → valor positivo
                .saldo(nuevoSaldo)
                .cuenta(cuenta)
                .build();

        Movimiento guardado = movimientoRepository.save(movimiento);
        log.info("Movimiento registrado. Nuevo saldo: {}", nuevoSaldo);

        return toDto(guardado);
    }

    @Override
    @Transactional(readOnly = true)
    public MovimientoResponseDto obtenerPorId(Long id) {
        return toDto(movimientoRepository.findById(id)
                .orElseThrow(() -> new MovimientoNotFoundException(id)));
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovimientoResponseDto> obtenerTodos() {
        return movimientoRepository.findAll().stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        Movimiento movimiento = movimientoRepository.findById(id)
                .orElseThrow(() -> new MovimientoNotFoundException(id));
        movimientoRepository.delete(movimiento);
    }

    // Lógica de negocio F2 y F3

    private BigDecimal calcularNuevoSaldo(Cuenta cuenta, MovimientoRequestDto dto) {
        BigDecimal saldoActual = cuenta.getSaldoDisponible();

        return switch (dto.getTipoMovimiento()) {
            case "DEPOSITO" -> saldoActual.add(dto.getValor());
            case "RETIRO" -> {
                // F3: Validar saldo suficiente antes del retiro
                if (saldoActual.compareTo(dto.getValor()) < 0) {
                    throw new SaldoInsuficienteException();
                }
                yield saldoActual.subtract(dto.getValor());
            }
            default -> throw new IllegalArgumentException(
                    "Tipo de movimiento inválido: " + dto.getTipoMovimiento()
            );
        };
    }

    private MovimientoResponseDto toDto(Movimiento m) {
        return MovimientoResponseDto.builder()
                .id(m.getId())
                .fecha(m.getFecha())
                .tipoMovimiento(m.getTipoMovimiento())
                .valor(m.getValor())
                .saldo(m.getSaldo())
                .numeroCuenta(m.getCuenta().getNumeroCuenta())
                .build();
    }
}
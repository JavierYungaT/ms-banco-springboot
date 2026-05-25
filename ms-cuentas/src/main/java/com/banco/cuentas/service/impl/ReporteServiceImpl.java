package com.banco.cuentas.service.impl;


import com.banco.cuentas.domain.entity.ClienteSnapshot;
import com.banco.cuentas.domain.entity.Movimiento;
import com.banco.cuentas.dto.ReporteDto;
import com.banco.cuentas.exception.ClienteSnapshotNotFoundException;
import com.banco.cuentas.repository.ClienteSnapshotRepository;
import com.banco.cuentas.repository.MovimientoRepository;
import com.banco.cuentas.service.ReporteService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReporteServiceImpl implements ReporteService {

    private final MovimientoRepository movimientoRepository;
    private final ClienteSnapshotRepository clienteSnapshotRepository;

    @Override
    @Transactional(readOnly = true)
    public List<ReporteDto> generarReporte(
            Long clienteId,
            LocalDateTime fechaInicio,
            LocalDateTime fechaFin) {

        log.info("Generando reporte para clienteId: {} entre {} y {}",
                clienteId, fechaInicio, fechaFin);

        ClienteSnapshot cliente = clienteSnapshotRepository
                .findById(clienteId)
                .orElseThrow(() -> new ClienteSnapshotNotFoundException(clienteId));

        List<Movimiento> movimientos = movimientoRepository
                .findByClienteIdAndFechaBetween(clienteId, fechaInicio, fechaFin);

        return movimientos.stream()
                .map(m -> ReporteDto.builder()
                        .fecha(m.getFecha())
                        .cliente(cliente.getNombre())
                        .numeroCuenta(m.getCuenta().getNumeroCuenta())
                        .tipo(m.getCuenta().getTipoCuenta())
                        .saldoInicial(m.getCuenta().getSaldoInicial())
                        .estado(m.getCuenta().getEstado())
                        .movimiento(m.getValor())
                        .saldoDisponible(m.getSaldo())
                        .build())
                .toList();
    }
}
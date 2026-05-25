package com.banco.cuentas.service.impl;

import com.banco.cuentas.domain.entity.Cuenta;
import com.banco.cuentas.domain.entity.Movimiento;
import com.banco.cuentas.dto.MovimientoRequestDto;
import com.banco.cuentas.dto.MovimientoResponseDto;
import com.banco.cuentas.exception.CuentaNotFoundException;
import com.banco.cuentas.exception.SaldoInsuficienteException;
import com.banco.cuentas.repository.CuentaRepository;
import com.banco.cuentas.repository.MovimientoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Tests unitarios - MovimientoServiceImpl")
class MovimientoServiceImplTest {

    @Mock
    private MovimientoRepository movimientoRepository;

    @Mock
    private CuentaRepository cuentaRepository;

    @InjectMocks
    private MovimientoServiceImpl movimientoService;

    private Cuenta cuentaMock;

    @BeforeEach
    void setUp() {
        cuentaMock = Cuenta.builder()
                .id(1L)
                .numeroCuenta("478758")
                .tipoCuenta("Ahorro")
                .saldoInicial(new BigDecimal("2000.00"))
                .saldoDisponible(new BigDecimal("2000.00"))
                .estado(true)
                .clienteId(1L)
                .build();
    }

    // TEST 1: Depósito exitoso

    @Test
    @DisplayName("Debe registrar un depósito y actualizar el saldo correctamente")
    void debeRegistrarDepositoExitosamente() {
        // ARRANGE
        MovimientoRequestDto dto = MovimientoRequestDto.builder()
                .numeroCuenta("478758")
                .valor(new BigDecimal("600.00"))
                .tipoMovimiento("DEPOSITO")
                .build();

        Movimiento movimientoGuardado = Movimiento.builder()
                .id(1L)
                .fecha(LocalDateTime.now())
                .tipoMovimiento("DEPOSITO")
                .valor(new BigDecimal("600.00"))
                .saldo(new BigDecimal("2600.00"))
                .cuenta(cuentaMock)
                .build();

        when(cuentaRepository.findByNumeroCuenta("478758"))
                .thenReturn(Optional.of(cuentaMock));
        when(cuentaRepository.save(any(Cuenta.class)))
                .thenReturn(cuentaMock);
        when(movimientoRepository.save(any(Movimiento.class)))
                .thenReturn(movimientoGuardado);

        // ACT
        MovimientoResponseDto resultado = movimientoService.registrar(dto);

        // ASSERT
        assertThat(resultado).isNotNull();
        assertThat(resultado.getSaldo())
                .isEqualByComparingTo(new BigDecimal("2600.00"));
        assertThat(resultado.getTipoMovimiento()).isEqualTo("DEPOSITO");

        verify(cuentaRepository, times(1)).save(any(Cuenta.class));
        verify(movimientoRepository, times(1)).save(any(Movimiento.class));
    }

    // TEST 2: Retiro exitoso

    @Test
    @DisplayName("Debe registrar un retiro y reducir el saldo correctamente")
    void debeRegistrarRetiroExitosamente() {
        // ARRANGE
        MovimientoRequestDto dto = MovimientoRequestDto.builder()
                .numeroCuenta("478758")
                .valor(new BigDecimal("575.00"))
                .tipoMovimiento("RETIRO")
                .build();

        Movimiento movimientoGuardado = Movimiento.builder()
                .id(2L)
                .fecha(LocalDateTime.now())
                .tipoMovimiento("RETIRO")
                .valor(new BigDecimal("-575.00"))
                .saldo(new BigDecimal("1425.00"))
                .cuenta(cuentaMock)
                .build();

        when(cuentaRepository.findByNumeroCuenta("478758"))
                .thenReturn(Optional.of(cuentaMock));
        when(cuentaRepository.save(any(Cuenta.class)))
                .thenReturn(cuentaMock);
        when(movimientoRepository.save(any(Movimiento.class)))
                .thenReturn(movimientoGuardado);

        // ACT
        MovimientoResponseDto resultado = movimientoService.registrar(dto);

        // ASSERT
        assertThat(resultado).isNotNull();
        assertThat(resultado.getValor())
                .isEqualByComparingTo(new BigDecimal("-575.00"));
        assertThat(resultado.getSaldo())
                .isEqualByComparingTo(new BigDecimal("1425.00"));
    }

    // TEST 3: F3 - Saldo insuficiente

    @Test
    @DisplayName("Debe lanzar SaldoInsuficienteException cuando el saldo no alcanza")
    void debeLanzarExcepcionSaldoInsuficiente() {
        // ARRANGE → cuenta con saldo 0
        cuentaMock.setSaldoDisponible(BigDecimal.ZERO);

        MovimientoRequestDto dto = MovimientoRequestDto.builder()
                .numeroCuenta("478758")
                .valor(new BigDecimal("540.00"))
                .tipoMovimiento("RETIRO")
                .build();

        when(cuentaRepository.findByNumeroCuenta("478758"))
                .thenReturn(Optional.of(cuentaMock));

        // ACT & ASSERT
        assertThatThrownBy(() -> movimientoService.registrar(dto))
                .isInstanceOf(SaldoInsuficienteException.class)
                .hasMessage("Saldo no disponible"); // Mensaje exacto del ejercicio F3

        // Verificar que NUNCA se guardó el movimiento
        verify(movimientoRepository, never()).save(any());
    }

    //  TEST 4: Cuenta no encontrada

    @Test
    @DisplayName("Debe lanzar CuentaNotFoundException si la cuenta no existe")
    void debeLanzarExcepcionSiCuentaNoExiste() {
        // ARRANGE
        MovimientoRequestDto dto = MovimientoRequestDto.builder()
                .numeroCuenta("999999")
                .valor(new BigDecimal("100.00"))
                .tipoMovimiento("DEPOSITO")
                .build();

        when(cuentaRepository.findByNumeroCuenta("999999"))
                .thenReturn(Optional.empty());

        // ACT & ASSERT
        assertThatThrownBy(() -> movimientoService.registrar(dto))
                .isInstanceOf(CuentaNotFoundException.class)
                .hasMessageContaining("999999");

        verify(movimientoRepository, never()).save(any());
    }
}
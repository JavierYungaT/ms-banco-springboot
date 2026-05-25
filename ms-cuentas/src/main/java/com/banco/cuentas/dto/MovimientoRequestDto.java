package com.banco.cuentas.dto;

import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MovimientoRequestDto {

    @NotBlank(message = "El número de cuenta es obligatorio")
    private String numeroCuenta;

    // Positivo = depósito, Negativo = retiro
    // El valor 0 no tiene sentido como movimiento
    @NotNull(message = "El valor del movimiento es obligatorio")
    @DecimalMin(value = "0.01", message = "El valor debe ser mayor a 0")
    private BigDecimal valor;

    @NotBlank(message = "El tipo de movimiento es obligatorio")
    @Pattern(regexp = "^(DEPOSITO|RETIRO)$",
            message = "El tipo debe ser 'DEPOSITO' o 'RETIRO'")
    private String tipoMovimiento;
}
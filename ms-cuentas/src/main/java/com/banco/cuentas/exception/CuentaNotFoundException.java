package com.banco.cuentas.exception;

public class CuentaNotFoundException extends RuntimeException {
    public CuentaNotFoundException(String numeroCuenta) {
        super("Cuenta no encontrada con número: " + numeroCuenta);
    }
    public CuentaNotFoundException(Long id) {
        super("Cuenta no encontrada con id: " + id);
    }
}
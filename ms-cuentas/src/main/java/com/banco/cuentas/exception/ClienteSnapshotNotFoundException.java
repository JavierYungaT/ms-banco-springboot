package com.banco.cuentas.exception;

public class ClienteSnapshotNotFoundException extends RuntimeException {
    public ClienteSnapshotNotFoundException(Long clienteId) {
        super("Cliente no encontrado con id: " + clienteId);
    }
}

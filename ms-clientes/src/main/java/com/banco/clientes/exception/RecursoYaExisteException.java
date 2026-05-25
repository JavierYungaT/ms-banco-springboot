package com.banco.clientes.exception;

public class RecursoYaExisteException extends RuntimeException {
    public RecursoYaExisteException(String mensaje) {
        super(mensaje);
    }
}
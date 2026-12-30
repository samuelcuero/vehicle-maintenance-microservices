package com.samuelcuero.mototaller.clientes.exceptions;

public class ServicioDependienteException extends RuntimeException {

    public ServicioDependienteException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}

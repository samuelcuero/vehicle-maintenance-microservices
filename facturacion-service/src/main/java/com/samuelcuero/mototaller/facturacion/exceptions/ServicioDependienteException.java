package com.samuelcuero.mototaller.facturacion.exceptions;

public class ServicioDependienteException extends RuntimeException {
    public ServicioDependienteException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}

package com.samuelcuero.mototaller.catalogo.exceptions;

public class ServicioDependienteException extends RuntimeException {
    public ServicioDependienteException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}

package com.samuelcuero.mototaller.mecanicos.exceptions;

public class ServicioDependienteException extends RuntimeException {
    public ServicioDependienteException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}

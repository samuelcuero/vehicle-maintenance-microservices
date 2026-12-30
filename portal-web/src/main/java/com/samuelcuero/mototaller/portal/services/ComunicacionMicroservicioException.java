package com.samuelcuero.mototaller.portal.services;

public class ComunicacionMicroservicioException extends RuntimeException {

    private final String servicioDestino;

    public ComunicacionMicroservicioException(String servicioDestino, String mensaje, Throwable causa) {
        super(mensaje, causa);
        this.servicioDestino = servicioDestino;
    }

    public String getServicioDestino() {
        return servicioDestino;
    }
}

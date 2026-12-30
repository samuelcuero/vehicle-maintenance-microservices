package com.samuelcuero.mototaller.facturacion.dto;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

public class ApiErrorResponse {

    private LocalDateTime timestamp = LocalDateTime.now();
    private int status;
    private String codigo;
    private String mensaje;
    private String campo;
    private Map<String, String> erroresCampo = new LinkedHashMap<>();
    private String ruta;

    public ApiErrorResponse() {
    }

    public ApiErrorResponse(int status, String codigo, String mensaje, String campo, String ruta) {
        this.timestamp = LocalDateTime.now();
        this.status = status;
        this.codigo = codigo;
        this.mensaje = mensaje;
        this.campo = campo;
        this.ruta = ruta;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }

    public String getCampo() {
        return campo;
    }

    public void setCampo(String campo) {
        this.campo = campo;
    }

    public Map<String, String> getErroresCampo() {
        return erroresCampo;
    }

    public void setErroresCampo(Map<String, String> erroresCampo) {
        this.erroresCampo = erroresCampo;
    }

    public String getRuta() {
        return ruta;
    }

    public void setRuta(String ruta) {
        this.ruta = ruta;
    }
}

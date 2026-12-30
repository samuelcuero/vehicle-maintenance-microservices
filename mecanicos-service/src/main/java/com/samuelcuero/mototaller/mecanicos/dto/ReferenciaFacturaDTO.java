package com.samuelcuero.mototaller.mecanicos.dto;

public class ReferenciaFacturaDTO {

    private boolean referenciado;
    private long cantidad;
    private String detalle;

    public ReferenciaFacturaDTO() {
    }

    public boolean isReferenciado() {
        return referenciado;
    }

    public void setReferenciado(boolean referenciado) {
        this.referenciado = referenciado;
    }

    public long getCantidad() {
        return cantidad;
    }

    public void setCantidad(long cantidad) {
        this.cantidad = cantidad;
    }

    public String getDetalle() {
        return detalle;
    }

    public void setDetalle(String detalle) {
        this.detalle = detalle;
    }
}

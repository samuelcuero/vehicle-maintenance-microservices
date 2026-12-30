package com.samuelcuero.mototaller.portal.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;

public class FacturaDTO {

    private Long facturaId;

    @NotBlank(message = "El número de factura es obligatorio.")
    @Size(max = 30, message = "El número de factura no puede superar 30 caracteres.")
    private String numeroFactura;

    @NotNull(message = "Debe seleccionar un cliente.")
    private Long clienteId;

    private String clienteNombre;
    private String clienteDocumento;

    @NotNull(message = "Debe seleccionar un vehículo.")
    private Long vehiculoId;

    private String vehiculoPlaca;
    private String vehiculoDescripcion;

    @NotNull(message = "Debe seleccionar un mecánico.")
    private Long mecanicoId;

    private String mecanicoNombre;

    @Min(value = 0, message = "El kilometraje de atención no puede ser negativo.")
    private Integer kilometrajeAtencion;

    private boolean inventarioSincronizado;
    private String estadoSincronizacion;
    private String detalleSincronizacion;

    @NotNull(message = "La fecha de la factura es obligatoria.")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime fechaFactura;

    @Size(max = 500, message = "La observación no puede superar 500 caracteres.")
    private String observacion;

    private BigDecimal subtotal;
    private BigDecimal iva;
    private BigDecimal total;
    private String estado = "REGISTRADA";

    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;

    private List<DetalleFacturaDTO> detalles = new ArrayList<>();

    public Long getFacturaId() {
        return facturaId;
    }

    public void setFacturaId(Long facturaId) {
        this.facturaId = facturaId;
    }

    public String getNumeroFactura() {
        return numeroFactura;
    }

    public void setNumeroFactura(String numeroFactura) {
        this.numeroFactura = numeroFactura;
    }

    public Long getClienteId() {
        return clienteId;
    }

    public void setClienteId(Long clienteId) {
        this.clienteId = clienteId;
    }

    public String getClienteNombre() {
        return clienteNombre;
    }

    public void setClienteNombre(String clienteNombre) {
        this.clienteNombre = clienteNombre;
    }

    public String getClienteDocumento() {
        return clienteDocumento;
    }

    public void setClienteDocumento(String clienteDocumento) {
        this.clienteDocumento = clienteDocumento;
    }

    public Long getVehiculoId() {
        return vehiculoId;
    }

    public void setVehiculoId(Long vehiculoId) {
        this.vehiculoId = vehiculoId;
    }

    public String getVehiculoPlaca() {
        return vehiculoPlaca;
    }

    public void setVehiculoPlaca(String vehiculoPlaca) {
        this.vehiculoPlaca = vehiculoPlaca;
    }

    public String getVehiculoDescripcion() {
        return vehiculoDescripcion;
    }

    public void setVehiculoDescripcion(String vehiculoDescripcion) {
        this.vehiculoDescripcion = vehiculoDescripcion;
    }

    public Long getMecanicoId() {
        return mecanicoId;
    }

    public void setMecanicoId(Long mecanicoId) {
        this.mecanicoId = mecanicoId;
    }

    public String getMecanicoNombre() {
        return mecanicoNombre;
    }

    public void setMecanicoNombre(String mecanicoNombre) {
        this.mecanicoNombre = mecanicoNombre;
    }

    public Integer getKilometrajeAtencion() {
        return kilometrajeAtencion;
    }

    public void setKilometrajeAtencion(Integer kilometrajeAtencion) {
        this.kilometrajeAtencion = kilometrajeAtencion;
    }

    public boolean isInventarioSincronizado() {
        return inventarioSincronizado;
    }

    public void setInventarioSincronizado(boolean inventarioSincronizado) {
        this.inventarioSincronizado = inventarioSincronizado;
    }

    public String getEstadoSincronizacion() {
        return estadoSincronizacion;
    }

    public void setEstadoSincronizacion(String estadoSincronizacion) {
        this.estadoSincronizacion = estadoSincronizacion;
    }

    public String getDetalleSincronizacion() {
        return detalleSincronizacion;
    }

    public void setDetalleSincronizacion(String detalleSincronizacion) {
        this.detalleSincronizacion = detalleSincronizacion;
    }

    public LocalDateTime getFechaFactura() {
        return fechaFactura;
    }

    public void setFechaFactura(LocalDateTime fechaFactura) {
        this.fechaFactura = fechaFactura;
    }

    public String getObservacion() {
        return observacion;
    }

    public void setObservacion(String observacion) {
        this.observacion = observacion;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }

    public BigDecimal getIva() {
        return iva;
    }

    public void setIva(BigDecimal iva) {
        this.iva = iva;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public LocalDateTime getFechaActualizacion() {
        return fechaActualizacion;
    }

    public void setFechaActualizacion(LocalDateTime fechaActualizacion) {
        this.fechaActualizacion = fechaActualizacion;
    }

    public List<DetalleFacturaDTO> getDetalles() {
        return detalles;
    }

    public void setDetalles(List<DetalleFacturaDTO> detalles) {
        this.detalles = detalles;
    }
}

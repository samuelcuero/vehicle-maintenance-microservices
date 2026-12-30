package com.samuelcuero.mototaller.clientes.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public class VehiculoDTO {

    private Long vehiculoId;

    @NotNull(message = "Debe seleccionar un cliente propietario.")
    private Long clienteId;

    private String clienteNombre;
    private String clienteDocumento;

    @NotBlank(message = "La placa es obligatoria.")
    @Size(max = 20, message = "La placa no puede superar 20 caracteres.")
    private String placa;

    @NotBlank(message = "La marca es obligatoria.")
    @Size(max = 80, message = "La marca no puede superar 80 caracteres.")
    private String marca;

    @Size(max = 255, message = "La línea no puede superar 255 caracteres.")
    private String linea;

    @Size(max = 255, message = "El modelo no puede superar 255 caracteres.")
    private String modelo;

    @Size(max = 255, message = "El color no puede superar 255 caracteres.")
    private String color;

    @NotNull(message = "El año del vehículo es obligatorio.")
    @Min(value = 1900, message = "El año debe ser igual o posterior a 1900.")
    @Max(value = 2100, message = "Ingrese un año válido.")
    private Integer anio;

    @NotNull(message = "El kilometraje actual es obligatorio.")
    @Min(value = 0, message = "El kilometraje actual no puede ser negativo.")
    private Integer kilometrajeActual;

    @NotNull(message = "Seleccione el estado del vehículo.")
    private Boolean estado;

    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;

    public Long getVehiculoId() {
        return vehiculoId;
    }

    public void setVehiculoId(Long vehiculoId) {
        this.vehiculoId = vehiculoId;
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

    public String getPlaca() {
        return placa;
    }

    public void setPlaca(String placa) {
        this.placa = placa;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public String getLinea() {
        return linea;
    }

    public void setLinea(String linea) {
        this.linea = linea;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public Integer getAnio() {
        return anio;
    }

    public void setAnio(Integer anio) {
        this.anio = anio;
    }

    public Integer getKilometrajeActual() {
        return kilometrajeActual;
    }

    public void setKilometrajeActual(Integer kilometrajeActual) {
        this.kilometrajeActual = kilometrajeActual;
    }

    public Boolean getEstado() {
        return estado;
    }

    public void setEstado(Boolean estado) {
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
}

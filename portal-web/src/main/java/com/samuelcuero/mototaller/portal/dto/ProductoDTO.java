package com.samuelcuero.mototaller.portal.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class ProductoDTO {

    private Long productoId;

    @NotBlank(message = "El código del producto es obligatorio.")
    @Size(max = 120, message = "El código no puede superar 120 caracteres.")
    private String codigo;

    @NotBlank(message = "Seleccione el estado del producto.")
    @Size(max = 40, message = "El estado no puede superar 40 caracteres.")
    private String estado;

    @NotBlank(message = "El nombre del producto es obligatorio.")
    @Size(max = 255, message = "El nombre no puede superar 255 caracteres.")
    private String nombre;

    @Size(max = 255, message = "La descripción no puede superar 255 caracteres.")
    private String descripcion;

    @Size(max = 255, message = "La observación no puede superar 255 caracteres.")
    private String observacion;

    @NotBlank(message = "La categoría del producto es obligatoria.")
    @Size(max = 80, message = "La categoría no puede superar 80 caracteres.")
    private String categoria;

    @NotBlank(message = "La unidad de medida es obligatoria.")
    @Size(max = 40, message = "La unidad de medida no puede superar 40 caracteres.")
    private String unidadMedida;

    @NotBlank(message = "La ubicación en almacén es obligatoria.")
    @Size(max = 80, message = "La ubicación en almacén no puede superar 80 caracteres.")
    private String ubicacionAlmacen;

    @NotNull(message = "El stock actual es obligatorio.")
    @DecimalMin(value = "0.0", inclusive = true, message = "El stock actual no puede ser negativo.")
    private Double stockActual;

    @NotNull(message = "El saldo mínimo es obligatorio.")
    @DecimalMin(value = "0.0", inclusive = true, message = "El saldo mínimo no puede ser negativo.")
    private Double saldoMinimo;

    @NotNull(message = "El saldo máximo es obligatorio.")
    @DecimalMin(value = "0.0", inclusive = true, message = "El saldo máximo no puede ser negativo.")
    private Double saldoMaximo;

    @NotNull(message = "El precio es obligatorio.")
    @DecimalMin(value = "0.01", message = "El precio debe ser mayor que cero.")
    private Double precio;

    private String fechaCreacion;

    public boolean isStockBajo() {
        return stockActual != null && saldoMinimo != null && stockActual <= saldoMinimo;
    }

    public Long getProductoId() {
        return productoId;
    }

    public void setProductoId(Long productoId) {
        this.productoId = productoId;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getObservacion() {
        return observacion;
    }

    public void setObservacion(String observacion) {
        this.observacion = observacion;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public String getUnidadMedida() {
        return unidadMedida;
    }

    public void setUnidadMedida(String unidadMedida) {
        this.unidadMedida = unidadMedida;
    }

    public String getUbicacionAlmacen() {
        return ubicacionAlmacen;
    }

    public void setUbicacionAlmacen(String ubicacionAlmacen) {
        this.ubicacionAlmacen = ubicacionAlmacen;
    }

    public Double getStockActual() {
        return stockActual;
    }

    public void setStockActual(Double stockActual) {
        this.stockActual = stockActual;
    }

    public Double getSaldoMinimo() {
        return saldoMinimo;
    }

    public void setSaldoMinimo(Double saldoMinimo) {
        this.saldoMinimo = saldoMinimo;
    }

    public Double getSaldoMaximo() {
        return saldoMaximo;
    }

    public void setSaldoMaximo(Double saldoMaximo) {
        this.saldoMaximo = saldoMaximo;
    }

    public Double getPrecio() {
        return precio;
    }

    public void setPrecio(Double precio) {
        this.precio = precio;
    }

    public String getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(String fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }
}

package com.samuelcuero.mototaller.catalogo.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "producto")
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "producto_id")
    private Long productoId;

    @Column(name = "codigo", nullable = false, unique = true, length = 120)
    private String codigo;

    @Column(name = "estado", nullable = false, length = 40)
    private String estado = "ACTIVO";

    @Column(name = "nombre", nullable = false)
    private String nombre;

    @Column(name = "descripcion")
    private String descripcion;

    @Column(name = "observacion")
    private String observacion;

    @Column(name = "categoria", nullable = false, length = 80)
    private String categoria = "Repuestos";

    @Column(name = "unidad_medida", nullable = false, length = 40)
    private String unidadMedida = "UNIDAD";

    @Column(name = "ubicacion_almacen", nullable = false, length = 80)
    private String ubicacionAlmacen = "Bodega Principal";

    @Column(name = "stock_actual", nullable = false)
    private Double stockActual = 0.0;

    @Column(name = "saldo_minimo", nullable = false)
    private Double saldoMinimo = 0.0;

    @Column(name = "saldo_maximo", nullable = false)
    private Double saldoMaximo = 0.0;

    @Column(name = "precio", nullable = false)
    private Double precio;

    @Column(name = "fecha_creacion")
    private String fechaCreacion;

    @PrePersist
    public void prePersist() {
        if (this.fechaCreacion == null || this.fechaCreacion.isBlank()) {
            this.fechaCreacion = LocalDateTime.now().toString();
        }
        if (this.estado == null || this.estado.isBlank()) {
            this.estado = "ACTIVO";
        }
        if (this.categoria == null || this.categoria.isBlank()) {
            this.categoria = "Repuestos";
        }
        if (this.unidadMedida == null || this.unidadMedida.isBlank()) {
            this.unidadMedida = "UNIDAD";
        }
        if (this.ubicacionAlmacen == null || this.ubicacionAlmacen.isBlank()) {
            this.ubicacionAlmacen = "Bodega Principal";
        }
        if (this.stockActual == null) {
            this.stockActual = 0.0;
        }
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

package com.samuelcuero.mototaller.facturacion.models;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entidad Factura desacoplada de otros microservicios:
 * - Sustituye @ManyToOne Cliente, Vehiculo y Mecanico por identificadores + snapshots.
 * - Conserva @OneToMany interno hacia DetalleFactura dentro de mototaller_facturacion.
 */
@Entity
@Table(name = "facturas")
public class Factura {

    public static final String SYNC_NO_APLICA = "NO_APLICA";
    public static final String SYNC_SINCRONIZADO = "SINCRONIZADO";
    public static final String SYNC_PENDIENTE = "PENDIENTE_SINCRONIZACION";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "factura_id")
    private Long facturaId;

    @Column(name = "numero_factura", nullable = false, unique = true, length = 30)
    private String numeroFactura;

    @Column(name = "cliente_id", nullable = false)
    private Long clienteId;

    @Column(name = "cliente_nombre", nullable = false, length = 120)
    private String clienteNombre;

    @Column(name = "cliente_documento", nullable = false, length = 60)
    private String clienteDocumento;

    @Column(name = "vehiculo_id", nullable = false)
    private Long vehiculoId;

    @Column(name = "vehiculo_placa", nullable = false, length = 20)
    private String vehiculoPlaca;

    @Column(name = "vehiculo_descripcion", nullable = false, length = 255)
    private String vehiculoDescripcion;

    @Column(name = "mecanico_id", nullable = false)
    private Long mecanicoId;

    @Column(name = "mecanico_nombre", nullable = false, length = 210)
    private String mecanicoNombre;

    @Column(name = "kilometraje_atencion")
    private Integer kilometrajeAtencion;

    @Column(name = "inventario_sincronizado", nullable = false)
    private boolean inventarioSincronizado = false;

    @Column(name = "estado_sincronizacion", nullable = false, length = 40)
    private String estadoSincronizacion = SYNC_NO_APLICA;

    @Column(name = "detalle_sincronizacion", length = 300)
    private String detalleSincronizacion;

    @Column(name = "fecha_factura")
    private LocalDateTime fechaFactura;

    @Column(name = "observacion", length = 500)
    private String observacion;

    @Column(name = "subtotal", precision = 12, scale = 2)
    private BigDecimal subtotal;

    @Column(name = "iva", precision = 12, scale = 2)
    private BigDecimal iva;

    @Column(name = "total", precision = 12, scale = 2)
    private BigDecimal total;

    @Column(name = "estado", length = 40)
    private String estado = "REGISTRADA";

    @Column(name = "fecha_creacion")
    private LocalDateTime fechaCreacion;

    @Column(name = "fecha_actualizacion")
    private LocalDateTime fechaActualizacion;

    @OneToMany(mappedBy = "factura", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DetalleFactura> detalles = new ArrayList<>();

    @PrePersist
    public void prePersist() {
        this.fechaCreacion = LocalDateTime.now();
        if (this.fechaFactura == null) {
            this.fechaFactura = LocalDateTime.now();
        }
        if (this.estado == null || this.estado.isBlank()) {
            this.estado = "REGISTRADA";
        }
        if (this.estadoSincronizacion == null || this.estadoSincronizacion.isBlank()) {
            this.estadoSincronizacion = SYNC_NO_APLICA;
        }
    }

    @PreUpdate
    public void preUpdate() {
        this.fechaActualizacion = LocalDateTime.now();
    }

    public void agregarDetalle(DetalleFactura detalle) {
        detalle.setFactura(this);
        this.detalles.add(detalle);
    }

    public void limpiarDetalles() {
        for (DetalleFactura detalle : this.detalles) {
            detalle.setFactura(null);
        }
        this.detalles.clear();
    }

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

    public List<DetalleFactura> getDetalles() {
        return detalles;
    }

    public void setDetalles(List<DetalleFactura> detalles) {
        this.detalles = detalles;
    }
}

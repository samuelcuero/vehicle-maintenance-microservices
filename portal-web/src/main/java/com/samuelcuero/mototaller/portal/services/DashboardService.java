package com.samuelcuero.mototaller.portal.services;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import com.samuelcuero.mototaller.portal.dto.ClienteDTO;
import com.samuelcuero.mototaller.portal.dto.DashboardResumenDTO;
import com.samuelcuero.mototaller.portal.dto.FacturaDTO;
import com.samuelcuero.mototaller.portal.dto.MecanicoDTO;
import com.samuelcuero.mototaller.portal.dto.ProductoDTO;

/**
 * Consolida indicadores operativos en vivo consultando los 4 microservicios de negocio
 * de forma tolerante a fallos: si un servicio está temporalmente inaccesible, se reporta
 * su estado como fuera de línea sin impedir la carga del panel principal.
 */
@Service
public class DashboardService {

    private final ClienteService clienteService;
    private final VehiculoService vehiculoService;
    private final MecanicoService mecanicoService;
    private final ProductoService productoService;
    private final FacturaService facturaService;

    public DashboardService(
            ClienteService clienteService,
            VehiculoService vehiculoService,
            MecanicoService mecanicoService,
            ProductoService productoService,
            FacturaService facturaService) {
        this.clienteService = clienteService;
        this.vehiculoService = vehiculoService;
        this.mecanicoService = mecanicoService;
        this.productoService = productoService;
        this.facturaService = facturaService;
    }

    public DashboardResumenDTO obtenerResumen() {
        long clientesActivos = 0;
        long totalVehiculos = 0;
        boolean clientesOnline = true;
        try {
            List<ClienteDTO> clientes = clienteService.listar();
            clientesActivos = clientes.stream()
                    .filter(c -> Boolean.TRUE.equals(c.getEstado()))
                    .count();
            totalVehiculos = vehiculoService.listar().size();
        } catch (RuntimeException ex) {
            clientesOnline = false;
        }

        long mecanicosActivos = 0;
        boolean mecanicosOnline = true;
        try {
            List<MecanicoDTO> mecanicos = mecanicoService.listar();
            mecanicosActivos = mecanicos.stream()
                    .filter(m -> Boolean.TRUE.equals(m.getEstado()))
                    .count();
        } catch (RuntimeException ex) {
            mecanicosOnline = false;
        }

        long productosActivos = 0;
        List<ProductoDTO> stockBajo = List.of();
        boolean catalogoOnline = true;
        try {
            List<ProductoDTO> productos = productoService.listar();
            productosActivos = productos.stream()
                    .filter(p -> "ACTIVO".equalsIgnoreCase(p.getEstado()))
                    .count();
            stockBajo = productos.stream()
                    .filter(p -> "ACTIVO".equalsIgnoreCase(p.getEstado()) && p.isStockBajo())
                    .sorted(Comparator.comparingDouble(p -> p.getStockActual() != null ? p.getStockActual() : 0.0))
                    .toList();
        } catch (RuntimeException ex) {
            catalogoOnline = false;
        }

        long facturasRegistradas = 0;
        long facturasPendientes = 0;
        BigDecimal ingresosTotales = BigDecimal.ZERO;
        List<FacturaDTO> ultimasFacturas = List.of();
        boolean facturacionOnline = true;
        try {
            List<FacturaDTO> facturas = facturaService.listar();
            facturasRegistradas = facturas.stream()
                    .filter(f -> "REGISTRADA".equalsIgnoreCase(f.getEstado()))
                    .count();
            facturasPendientes = facturas.stream()
                    .filter(f -> "PENDIENTE_SINCRONIZACION".equalsIgnoreCase(f.getEstadoSincronizacion()))
                    .count();
            ingresosTotales = facturas.stream()
                    .filter(f -> "REGISTRADA".equalsIgnoreCase(f.getEstado()) && f.getTotal() != null)
                    .map(FacturaDTO::getTotal)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            ultimasFacturas = facturas.stream()
                    .sorted(Comparator.comparing(
                            FacturaDTO::getFacturaId,
                            Comparator.nullsLast(Comparator.reverseOrder())))
                    .limit(5)
                    .toList();
        } catch (RuntimeException ex) {
            facturacionOnline = false;
        }

        return new DashboardResumenDTO(
                clientesActivos,
                totalVehiculos,
                mecanicosActivos,
                productosActivos,
                facturasRegistradas,
                facturasPendientes,
                ingresosTotales,
                stockBajo,
                ultimasFacturas,
                clientesOnline,
                mecanicosOnline,
                catalogoOnline,
                facturacionOnline);
    }
}

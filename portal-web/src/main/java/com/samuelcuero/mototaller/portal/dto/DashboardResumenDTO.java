package com.samuelcuero.mototaller.portal.dto;

import java.math.BigDecimal;
import java.util.List;

public record DashboardResumenDTO(
        long totalClientesActivos,
        long totalVehiculos,
        long totalMecanicosActivos,
        long totalProductosActivos,
        long totalFacturasRegistradas,
        long facturasPendientesSync,
        BigDecimal ingresosTotales,
        List<ProductoDTO> productosStockBajo,
        List<FacturaDTO> ultimasFacturas,
        boolean clientesOnline,
        boolean mecanicosOnline,
        boolean catalogoOnline,
        boolean facturacionOnline) {

    public boolean todosEnLinea() {
        return clientesOnline && mecanicosOnline && catalogoOnline && facturacionOnline;
    }
}

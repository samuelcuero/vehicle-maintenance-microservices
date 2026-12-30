package com.samuelcuero.mototaller.facturacion.mappers;

import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;
import com.samuelcuero.mototaller.facturacion.dto.DetalleFacturaDTO;
import com.samuelcuero.mototaller.facturacion.dto.FacturaDTO;
import com.samuelcuero.mototaller.facturacion.models.DetalleFactura;
import com.samuelcuero.mototaller.facturacion.models.Factura;

@Component
public class FacturaMapper {

    public FacturaDTO toDTO(Factura e, boolean incluirDetalles) {
        if (e == null) {
            return null;
        }
        FacturaDTO d = new FacturaDTO();
        d.setFacturaId(e.getFacturaId());
        d.setNumeroFactura(e.getNumeroFactura());
        d.setClienteId(e.getClienteId());
        d.setClienteNombre(e.getClienteNombre());
        d.setClienteDocumento(e.getClienteDocumento());
        d.setVehiculoId(e.getVehiculoId());
        d.setVehiculoPlaca(e.getVehiculoPlaca());
        d.setVehiculoDescripcion(e.getVehiculoDescripcion());
        d.setMecanicoId(e.getMecanicoId());
        d.setMecanicoNombre(e.getMecanicoNombre());
        d.setKilometrajeAtencion(e.getKilometrajeAtencion());
        d.setInventarioSincronizado(e.isInventarioSincronizado());
        d.setEstadoSincronizacion(e.getEstadoSincronizacion());
        d.setDetalleSincronizacion(e.getDetalleSincronizacion());
        d.setFechaFactura(e.getFechaFactura());
        d.setObservacion(e.getObservacion());
        d.setSubtotal(e.getSubtotal());
        d.setIva(e.getIva());
        d.setTotal(e.getTotal());
        d.setEstado(e.getEstado());
        d.setFechaCreacion(e.getFechaCreacion());
        d.setFechaActualizacion(e.getFechaActualizacion());

        if (incluirDetalles && e.getDetalles() != null) {
            List<DetalleFacturaDTO> detallesDto = e.getDetalles().stream()
                    .map(this::toDetalleDTO)
                    .collect(Collectors.toList());
            d.setDetalles(detallesDto);
        }
        return d;
    }

    public DetalleFacturaDTO toDetalleDTO(DetalleFactura d) {
        if (d == null) {
            return null;
        }
        DetalleFacturaDTO dto = new DetalleFacturaDTO();
        dto.setDetalleFacturaId(d.getDetalleFacturaId());
        dto.setTipoItem(d.getTipoItem());
        dto.setTipoServicioId(d.getTipoServicioId());
        dto.setProductoId(d.getProductoId());
        if ("PRODUCTO".equalsIgnoreCase(d.getTipoItem())) {
            dto.setProductoNombre(d.getCatalogoNombre());
        } else {
            dto.setTipoServicioNombre(d.getCatalogoNombre());
        }
        dto.setDescripcion(d.getDescripcion());
        dto.setCantidad(d.getCantidad());
        dto.setValorUnitario(d.getValorUnitario());
        dto.setSubtotal(d.getSubtotal());
        return dto;
    }
}

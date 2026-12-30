package com.samuelcuero.mototaller.catalogo.mappers;

import org.springframework.stereotype.Component;
import com.samuelcuero.mototaller.catalogo.dto.ProductoDTO;
import com.samuelcuero.mototaller.catalogo.models.Producto;

@Component
public class ProductoMapper {

    public ProductoDTO toDTO(Producto e) {
        if (e == null) {
            return null;
        }
        ProductoDTO d = new ProductoDTO();
        d.setProductoId(e.getProductoId());
        d.setCodigo(e.getCodigo());
        d.setEstado(e.getEstado());
        d.setNombre(e.getNombre());
        d.setDescripcion(e.getDescripcion());
        d.setObservacion(e.getObservacion());
        d.setCategoria(e.getCategoria());
        d.setUnidadMedida(e.getUnidadMedida());
        d.setUbicacionAlmacen(e.getUbicacionAlmacen());
        d.setStockActual(e.getStockActual());
        d.setSaldoMinimo(e.getSaldoMinimo());
        d.setSaldoMaximo(e.getSaldoMaximo());
        d.setPrecio(e.getPrecio());
        d.setFechaCreacion(e.getFechaCreacion());
        return d;
    }

    public Producto toEntity(ProductoDTO d) {
        Producto e = new Producto();
        actualizarEntity(e, d);
        return e;
    }

    public void actualizarEntity(Producto e, ProductoDTO d) {
        e.setCodigo(trimOrNull(d.getCodigo()));
        if (d.getEstado() != null && !d.getEstado().isBlank()) {
            e.setEstado(d.getEstado().trim());
        }
        e.setNombre(trimOrNull(d.getNombre()));
        e.setDescripcion(trimOrNull(d.getDescripcion()));
        e.setObservacion(trimOrNull(d.getObservacion()));
        e.setCategoria(trimOrNull(d.getCategoria()));
        e.setUnidadMedida(trimOrNull(d.getUnidadMedida()));
        e.setUbicacionAlmacen(trimOrNull(d.getUbicacionAlmacen()));
        e.setStockActual(d.getStockActual());
        e.setSaldoMinimo(d.getSaldoMinimo());
        e.setSaldoMaximo(d.getSaldoMaximo());
        e.setPrecio(d.getPrecio());
    }

    private String trimOrNull(String valor) {
        if (valor == null) {
            return null;
        }
        String limpio = valor.trim();
        return limpio.isEmpty() ? null : limpio;
    }
}

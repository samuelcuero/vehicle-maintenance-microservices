package com.samuelcuero.mototaller.catalogo.mappers;

import org.springframework.stereotype.Component;
import com.samuelcuero.mototaller.catalogo.dto.TipoServicioDTO;
import com.samuelcuero.mototaller.catalogo.models.TipoServicio;

@Component
public class TipoServicioMapper {

    public TipoServicioDTO toDTO(TipoServicio e) {
        if (e == null) {
            return null;
        }
        TipoServicioDTO d = new TipoServicioDTO();
        d.setTipoServicioId(e.getTipoServicioId());
        d.setNombre(e.getNombre());
        d.setDescripcion(e.getDescripcion());
        d.setPrecioBase(e.getPrecioBase());
        d.setEstado(e.getEstado());
        d.setFechaCreacion(e.getFechaCreacion());
        d.setFechaActualizacion(e.getFechaActualizacion());
        return d;
    }

    public TipoServicio toEntity(TipoServicioDTO d) {
        TipoServicio e = new TipoServicio();
        actualizarEntity(e, d);
        return e;
    }

    public void actualizarEntity(TipoServicio e, TipoServicioDTO d) {
        e.setNombre(trimOrNull(d.getNombre()));
        e.setDescripcion(trimOrNull(d.getDescripcion()));
        e.setPrecioBase(d.getPrecioBase());
        if (d.getEstado() != null) {
            e.setEstado(d.getEstado());
        }
    }

    private String trimOrNull(String valor) {
        if (valor == null) {
            return null;
        }
        String limpio = valor.trim();
        return limpio.isEmpty() ? null : limpio;
    }
}

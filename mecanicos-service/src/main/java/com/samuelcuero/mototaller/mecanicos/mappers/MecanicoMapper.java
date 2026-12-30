package com.samuelcuero.mototaller.mecanicos.mappers;

import org.springframework.stereotype.Component;
import com.samuelcuero.mototaller.mecanicos.dto.MecanicoDTO;
import com.samuelcuero.mototaller.mecanicos.models.Mecanico;

@Component
public class MecanicoMapper {

    public MecanicoDTO toDTO(Mecanico e) {
        if (e == null) {
            return null;
        }
        MecanicoDTO d = new MecanicoDTO();
        d.setMecanicoId(e.getMecanicoId());
        d.setTipoDocumento(e.getTipoDocumento());
        d.setNumeroDocumento(e.getNumeroDocumento());
        d.setNombres(e.getNombres());
        d.setApellidos(e.getApellidos());
        d.setTelefono(e.getTelefono());
        d.setCorreo(e.getCorreo());
        d.setEspecialidad(e.getEspecialidad());
        d.setEstado(e.getEstado());
        d.setFechaCreacion(e.getFechaCreacion());
        d.setFechaActualizacion(e.getFechaActualizacion());
        return d;
    }

    public Mecanico toEntity(MecanicoDTO d) {
        Mecanico e = new Mecanico();
        actualizarEntity(e, d);
        return e;
    }

    public void actualizarEntity(Mecanico e, MecanicoDTO d) {
        e.setTipoDocumento(trimOrNull(d.getTipoDocumento()));
        e.setNumeroDocumento(trimOrNull(d.getNumeroDocumento()));
        e.setNombres(trimOrNull(d.getNombres()));
        e.setApellidos(trimOrNull(d.getApellidos()));
        e.setTelefono(trimOrNull(d.getTelefono()));
        e.setCorreo(trimOrNull(d.getCorreo()));
        e.setEspecialidad(trimOrNull(d.getEspecialidad()));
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

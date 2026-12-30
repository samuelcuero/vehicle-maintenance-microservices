package com.samuelcuero.mototaller.clientes.mappers;

import org.springframework.stereotype.Component;
import com.samuelcuero.mototaller.clientes.dto.ClienteDTO;
import com.samuelcuero.mototaller.clientes.models.Cliente;

@Component
public class ClienteMapper {

    public ClienteDTO toDTO(Cliente e) {
        if (e == null) {
            return null;
        }
        ClienteDTO d = new ClienteDTO();
        d.setClienteId(e.getClienteId());
        d.setTipoDocumento(e.getTipoDocumento());
        d.setNumeroDocumento(e.getNumeroDocumento());
        d.setNombres(e.getNombres());
        d.setTelefono(e.getTelefono());
        d.setCorreo(e.getCorreo());
        d.setDireccion(e.getDireccion());
        d.setEstado(e.getEstado());
        d.setFechaCreacion(e.getFechaCreacion());
        d.setFechaActualizacion(e.getFechaActualizacion());
        return d;
    }

    public Cliente toEntity(ClienteDTO d) {
        Cliente e = new Cliente();
        actualizarEntity(e, d);
        return e;
    }

    public void actualizarEntity(Cliente e, ClienteDTO d) {
        e.setTipoDocumento(trimOrNull(d.getTipoDocumento()));
        e.setNumeroDocumento(trimOrNull(d.getNumeroDocumento()));
        e.setNombres(trimOrNull(d.getNombres()));
        e.setTelefono(trimOrNull(d.getTelefono()));
        e.setCorreo(trimOrNull(d.getCorreo()));
        e.setDireccion(trimOrNull(d.getDireccion()));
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

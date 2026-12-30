package com.samuelcuero.mototaller.clientes.mappers;

import org.springframework.stereotype.Component;
import com.samuelcuero.mototaller.clientes.dto.VehiculoDTO;
import com.samuelcuero.mototaller.clientes.models.Cliente;
import com.samuelcuero.mototaller.clientes.models.Vehiculo;

@Component
public class VehiculoMapper {

    public VehiculoDTO toDTO(Vehiculo e) {
        if (e == null) {
            return null;
        }
        VehiculoDTO d = new VehiculoDTO();
        d.setVehiculoId(e.getVehiculoId());
        if (e.getCliente() != null) {
            d.setClienteId(e.getCliente().getClienteId());
            d.setClienteNombre(e.getCliente().getNombres());
            d.setClienteDocumento(
                    e.getCliente().getTipoDocumento() + " " + e.getCliente().getNumeroDocumento());
        }
        d.setPlaca(e.getPlaca());
        d.setMarca(e.getMarca());
        d.setLinea(e.getLinea());
        d.setModelo(e.getModelo());
        d.setColor(e.getColor());
        d.setAnio(e.getAnio());
        d.setKilometrajeActual(e.getKilometrajeActual());
        d.setEstado(e.getEstado());
        d.setFechaCreacion(e.getFechaCreacion());
        d.setFechaActualizacion(e.getFechaActualizacion());
        return d;
    }

    public Vehiculo toEntity(VehiculoDTO d, Cliente cliente) {
        Vehiculo e = new Vehiculo();
        actualizarEntity(e, d, cliente);
        return e;
    }

    public void actualizarEntity(Vehiculo e, VehiculoDTO d, Cliente cliente) {
        e.setCliente(cliente);
        e.setPlaca(d.getPlaca() != null ? d.getPlaca().trim().toUpperCase() : null);
        e.setMarca(trimOrNull(d.getMarca()));
        e.setLinea(trimOrNull(d.getLinea()));
        e.setModelo(trimOrNull(d.getModelo()));
        e.setColor(trimOrNull(d.getColor()));
        e.setAnio(d.getAnio());
        e.setKilometrajeActual(d.getKilometrajeActual());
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

package com.samuelcuero.mototaller.facturacion.dto;

import java.math.BigDecimal;

public class CatalogosRemotosDTO {

    public record ClienteRemotoDTO(
            Long clienteId,
            String tipoDocumento,
            String numeroDocumento,
            String nombres,
            Boolean estado) {
    }

    public record VehiculoRemotoDTO(
            Long vehiculoId,
            Long clienteId,
            String placa,
            String marca,
            String linea,
            Integer kilometrajeActual,
            Boolean estado) {
    }

    public record MecanicoRemotoDTO(
            Long mecanicoId,
            String nombres,
            String apellidos,
            String especialidad,
            Boolean estado) {
    }

    public record ProductoRemotoDTO(
            Long productoId,
            String codigo,
            String nombre,
            Double precio,
            Double stockActual,
            String estado) {
    }

    public record TipoServicioRemotoDTO(
            Long tipoServicioId,
            String nombre,
            BigDecimal precioBase,
            Boolean estado) {
    }

    public record AjusteStockItemDTO(
            Long productoId,
            Double cantidadDelta) {
    }
}

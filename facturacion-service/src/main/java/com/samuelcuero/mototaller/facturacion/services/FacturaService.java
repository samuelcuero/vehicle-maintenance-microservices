package com.samuelcuero.mototaller.facturacion.services;

import java.util.List;
import com.samuelcuero.mototaller.facturacion.dto.FacturaDTO;
import com.samuelcuero.mototaller.facturacion.dto.ReferenciaFacturaDTO;

public interface FacturaService {

    List<FacturaDTO> listar();

    List<FacturaDTO> buscar(String filtro);

    FacturaDTO buscarPorId(Long id);

    FacturaDTO buscarPorNumero(String numeroFactura);

    FacturaDTO guardar(FacturaDTO dto);

    FacturaDTO actualizar(Long id, FacturaDTO dto);

    FacturaDTO reintentarSincronizacion(Long id);

    void eliminar(Long id);

    ReferenciaFacturaDTO consultarReferencias(
            Long clienteId,
            Long vehiculoId,
            Long mecanicoId,
            Long productoId,
            Long tipoServicioId);
}

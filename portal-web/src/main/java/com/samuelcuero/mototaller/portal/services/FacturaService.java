package com.samuelcuero.mototaller.portal.services;

import java.util.List;
import com.samuelcuero.mototaller.portal.dto.FacturaDTO;

public interface FacturaService {
    List<FacturaDTO> listar();
    List<FacturaDTO> buscar(String filtro);
    FacturaDTO buscarPorId(Long id);
    FacturaDTO guardar(FacturaDTO dto);
    FacturaDTO actualizar(Long id, FacturaDTO dto);
    FacturaDTO reintentarSincronizacion(Long id);
    void eliminar(Long id);
}

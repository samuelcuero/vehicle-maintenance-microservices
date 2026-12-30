package com.samuelcuero.mototaller.portal.services;

import java.util.List;
import com.samuelcuero.mototaller.portal.dto.VehiculoDTO;

public interface VehiculoService {
    List<VehiculoDTO> listar();
    List<VehiculoDTO> buscar(String filtro);
    VehiculoDTO buscarPorId(Long id);
    VehiculoDTO guardar(VehiculoDTO dto);
    VehiculoDTO actualizar(Long id, VehiculoDTO dto);
    void eliminar(Long id);
}

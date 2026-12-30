package com.samuelcuero.mototaller.portal.services;

import java.util.List;
import com.samuelcuero.mototaller.portal.dto.TipoServicioDTO;

public interface TipoServicioService {
    List<TipoServicioDTO> listar();
    List<TipoServicioDTO> buscar(String filtro);
    TipoServicioDTO buscarPorId(Long id);
    TipoServicioDTO guardar(TipoServicioDTO dto);
    TipoServicioDTO actualizar(Long id, TipoServicioDTO dto);
    void eliminar(Long id);
}

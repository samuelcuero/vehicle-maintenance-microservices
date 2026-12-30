package com.samuelcuero.mototaller.portal.services;

import java.util.List;
import com.samuelcuero.mototaller.portal.dto.MecanicoDTO;

public interface MecanicoService {
    List<MecanicoDTO> listar();
    List<MecanicoDTO> buscar(String filtro);
    MecanicoDTO buscarPorId(Long id);
    MecanicoDTO guardar(MecanicoDTO dto);
    MecanicoDTO actualizar(Long id, MecanicoDTO dto);
    void eliminar(Long id);
}

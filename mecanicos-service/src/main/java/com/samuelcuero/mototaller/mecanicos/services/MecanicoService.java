package com.samuelcuero.mototaller.mecanicos.services;

import java.util.List;
import com.samuelcuero.mototaller.mecanicos.dto.MecanicoDTO;

public interface MecanicoService {

    List<MecanicoDTO> listar();

    List<MecanicoDTO> buscar(String filtro);

    MecanicoDTO buscarPorId(Long id);

    MecanicoDTO buscarPorDocumento(String numeroDocumento);

    MecanicoDTO guardar(MecanicoDTO dto);

    MecanicoDTO actualizar(Long id, MecanicoDTO dto);

    void eliminar(Long id);
}

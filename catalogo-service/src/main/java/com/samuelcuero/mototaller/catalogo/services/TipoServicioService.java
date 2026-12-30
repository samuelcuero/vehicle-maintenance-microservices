package com.samuelcuero.mototaller.catalogo.services;

import java.util.List;
import com.samuelcuero.mototaller.catalogo.dto.TipoServicioDTO;

public interface TipoServicioService {

    List<TipoServicioDTO> listar();

    List<TipoServicioDTO> buscar(String filtro);

    TipoServicioDTO buscarPorId(Long id);

    TipoServicioDTO buscarPorNombre(String nombre);

    TipoServicioDTO guardar(TipoServicioDTO dto);

    TipoServicioDTO actualizar(Long id, TipoServicioDTO dto);

    void eliminar(Long id);
}

package com.samuelcuero.mototaller.portal.services;

import java.util.List;
import com.samuelcuero.mototaller.portal.dto.ClienteDTO;

public interface ClienteService {
    List<ClienteDTO> listar();
    List<ClienteDTO> buscar(String filtro);
    ClienteDTO buscarPorId(Long id);
    ClienteDTO guardar(ClienteDTO dto);
    ClienteDTO actualizar(Long id, ClienteDTO dto);
    void eliminar(Long id);
}

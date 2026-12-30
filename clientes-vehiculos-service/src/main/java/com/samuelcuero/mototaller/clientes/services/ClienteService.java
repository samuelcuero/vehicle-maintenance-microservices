package com.samuelcuero.mototaller.clientes.services;

import java.util.List;
import com.samuelcuero.mototaller.clientes.dto.ClienteDTO;

public interface ClienteService {

    List<ClienteDTO> listar();

    List<ClienteDTO> buscar(String filtro);

    ClienteDTO buscarPorId(Long id);

    ClienteDTO buscarPorDocumento(String numeroDocumento);

    ClienteDTO guardar(ClienteDTO dto);

    ClienteDTO actualizar(Long id, ClienteDTO dto);

    void eliminar(Long id);
}

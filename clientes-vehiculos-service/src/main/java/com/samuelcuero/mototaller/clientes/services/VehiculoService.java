package com.samuelcuero.mototaller.clientes.services;

import java.util.List;
import com.samuelcuero.mototaller.clientes.dto.VehiculoDTO;

public interface VehiculoService {

    List<VehiculoDTO> listar();

    List<VehiculoDTO> listarPorCliente(Long clienteId);

    List<VehiculoDTO> buscar(String filtro);

    VehiculoDTO buscarPorId(Long id);

    VehiculoDTO buscarPorPlaca(String placa);

    VehiculoDTO guardar(VehiculoDTO dto);

    VehiculoDTO actualizar(Long id, VehiculoDTO dto);

    VehiculoDTO actualizarKilometraje(Long id, Integer kilometrajeActual);

    void eliminar(Long id);
}

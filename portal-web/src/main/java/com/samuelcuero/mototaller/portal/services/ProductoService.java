package com.samuelcuero.mototaller.portal.services;

import java.util.List;
import com.samuelcuero.mototaller.portal.dto.ProductoDTO;

public interface ProductoService {
    List<ProductoDTO> listar();
    List<ProductoDTO> buscar(String filtro);
    ProductoDTO buscarPorId(Long id);
    ProductoDTO guardar(ProductoDTO dto);
    ProductoDTO actualizar(Long id, ProductoDTO dto);
    void eliminar(Long id);
}

package com.samuelcuero.mototaller.catalogo.services;

import java.util.List;
import com.samuelcuero.mototaller.catalogo.dto.AjusteStockItemDTO;
import com.samuelcuero.mototaller.catalogo.dto.ProductoDTO;

public interface ProductoService {

    List<ProductoDTO> listar();

    List<ProductoDTO> buscar(String filtro);

    ProductoDTO buscarPorId(Long id);

    ProductoDTO buscarPorCodigo(String codigo);

    ProductoDTO guardar(ProductoDTO dto);

    ProductoDTO actualizar(Long id, ProductoDTO dto);

    List<ProductoDTO> ajustarStockLote(List<AjusteStockItemDTO> ajustes);

    void eliminar(Long id);
}

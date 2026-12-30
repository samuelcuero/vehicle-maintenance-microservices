package com.samuelcuero.mototaller.catalogo.controllers;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.samuelcuero.mototaller.catalogo.dto.AjusteStockItemDTO;
import com.samuelcuero.mototaller.catalogo.dto.ProductoDTO;
import com.samuelcuero.mototaller.catalogo.services.ProductoService;

@RestController
@RequestMapping("/api/v1/productos")
public class ProductoRestController {

    private final ProductoService productoService;

    public ProductoRestController(ProductoService productoService) {
        this.productoService = productoService;
    }

    @GetMapping
    public List<ProductoDTO> listar(@RequestParam(required = false) String filtro) {
        if (filtro != null && !filtro.isBlank()) {
            return productoService.buscar(filtro);
        }
        return productoService.listar();
    }

    @GetMapping("/{id}")
    public ProductoDTO obtener(@PathVariable Long id) {
        return productoService.buscarPorId(id);
    }

    @GetMapping("/codigo/{codigo}")
    public ProductoDTO obtenerPorCodigo(@PathVariable String codigo) {
        return productoService.buscarPorCodigo(codigo);
    }

    @PostMapping
    public ResponseEntity<ProductoDTO> crear(@Valid @RequestBody ProductoDTO dto) {
        dto.setProductoId(null);
        ProductoDTO creado = productoService.guardar(dto);
        return ResponseEntity
                .created(URI.create("/api/v1/productos/" + creado.getProductoId()))
                .body(creado);
    }

    @PutMapping("/{id}")
    public ProductoDTO actualizar(@PathVariable Long id, @Valid @RequestBody ProductoDTO dto) {
        return productoService.actualizar(id, dto);
    }

    @PostMapping("/ajustar-stock")
    public List<ProductoDTO> ajustarStock(@RequestBody List<AjusteStockItemDTO> ajustes) {
        return productoService.ajustarStockLote(ajustes);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        productoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}

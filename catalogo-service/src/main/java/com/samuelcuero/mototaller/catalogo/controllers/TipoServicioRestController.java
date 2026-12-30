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
import com.samuelcuero.mototaller.catalogo.dto.TipoServicioDTO;
import com.samuelcuero.mototaller.catalogo.services.TipoServicioService;

@RestController
@RequestMapping("/api/v1/tipo-servicios")
public class TipoServicioRestController {

    private final TipoServicioService tipoServicioService;

    public TipoServicioRestController(TipoServicioService tipoServicioService) {
        this.tipoServicioService = tipoServicioService;
    }

    @GetMapping
    public List<TipoServicioDTO> listar(@RequestParam(required = false) String filtro) {
        if (filtro != null && !filtro.isBlank()) {
            return tipoServicioService.buscar(filtro);
        }
        return tipoServicioService.listar();
    }

    @GetMapping("/{id}")
    public TipoServicioDTO obtener(@PathVariable Long id) {
        return tipoServicioService.buscarPorId(id);
    }

    @GetMapping("/nombre/{nombre}")
    public TipoServicioDTO obtenerPorNombre(@PathVariable String nombre) {
        return tipoServicioService.buscarPorNombre(nombre);
    }

    @PostMapping
    public ResponseEntity<TipoServicioDTO> crear(@Valid @RequestBody TipoServicioDTO dto) {
        dto.setTipoServicioId(null);
        TipoServicioDTO creado = tipoServicioService.guardar(dto);
        return ResponseEntity
                .created(URI.create("/api/v1/tipo-servicios/" + creado.getTipoServicioId()))
                .body(creado);
    }

    @PutMapping("/{id}")
    public TipoServicioDTO actualizar(@PathVariable Long id, @Valid @RequestBody TipoServicioDTO dto) {
        return tipoServicioService.actualizar(id, dto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        tipoServicioService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}

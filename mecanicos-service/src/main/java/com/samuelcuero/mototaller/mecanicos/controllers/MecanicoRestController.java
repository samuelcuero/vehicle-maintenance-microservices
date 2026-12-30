package com.samuelcuero.mototaller.mecanicos.controllers;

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
import com.samuelcuero.mototaller.mecanicos.dto.MecanicoDTO;
import com.samuelcuero.mototaller.mecanicos.services.MecanicoService;

@RestController
@RequestMapping("/api/v1/mecanicos")
public class MecanicoRestController {

    private final MecanicoService mecanicoService;

    public MecanicoRestController(MecanicoService mecanicoService) {
        this.mecanicoService = mecanicoService;
    }

    @GetMapping
    public List<MecanicoDTO> listar(@RequestParam(required = false) String filtro) {
        if (filtro != null && !filtro.isBlank()) {
            return mecanicoService.buscar(filtro);
        }
        return mecanicoService.listar();
    }

    @GetMapping("/{id}")
    public MecanicoDTO obtener(@PathVariable Long id) {
        return mecanicoService.buscarPorId(id);
    }

    @GetMapping("/documento/{numeroDocumento}")
    public MecanicoDTO obtenerPorDocumento(@PathVariable String numeroDocumento) {
        return mecanicoService.buscarPorDocumento(numeroDocumento);
    }

    @PostMapping
    public ResponseEntity<MecanicoDTO> crear(@Valid @RequestBody MecanicoDTO dto) {
        dto.setMecanicoId(null);
        MecanicoDTO creado = mecanicoService.guardar(dto);
        return ResponseEntity
                .created(URI.create("/api/v1/mecanicos/" + creado.getMecanicoId()))
                .body(creado);
    }

    @PutMapping("/{id}")
    public MecanicoDTO actualizar(@PathVariable Long id, @Valid @RequestBody MecanicoDTO dto) {
        return mecanicoService.actualizar(id, dto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        mecanicoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}

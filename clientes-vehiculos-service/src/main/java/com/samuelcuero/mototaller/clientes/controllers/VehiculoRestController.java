package com.samuelcuero.mototaller.clientes.controllers;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.samuelcuero.mototaller.clientes.dto.ActualizarKilometrajeDTO;
import com.samuelcuero.mototaller.clientes.dto.VehiculoDTO;
import com.samuelcuero.mototaller.clientes.services.VehiculoService;

@RestController
@RequestMapping("/api/v1/vehiculos")
public class VehiculoRestController {

    private final VehiculoService vehiculoService;

    public VehiculoRestController(VehiculoService vehiculoService) {
        this.vehiculoService = vehiculoService;
    }

    @GetMapping
    public List<VehiculoDTO> listar(
            @RequestParam(required = false) String filtro,
            @RequestParam(required = false) Long clienteId) {
        if (clienteId != null) {
            return vehiculoService.listarPorCliente(clienteId);
        }
        if (filtro != null && !filtro.isBlank()) {
            return vehiculoService.buscar(filtro);
        }
        return vehiculoService.listar();
    }

    @GetMapping("/{id}")
    public VehiculoDTO obtener(@PathVariable Long id) {
        return vehiculoService.buscarPorId(id);
    }

    @GetMapping("/placa/{placa}")
    public VehiculoDTO obtenerPorPlaca(@PathVariable String placa) {
        return vehiculoService.buscarPorPlaca(placa);
    }

    @PostMapping
    public ResponseEntity<VehiculoDTO> crear(@Valid @RequestBody VehiculoDTO dto) {
        dto.setVehiculoId(null);
        VehiculoDTO creado = vehiculoService.guardar(dto);
        return ResponseEntity
                .created(URI.create("/api/v1/vehiculos/" + creado.getVehiculoId()))
                .body(creado);
    }

    @PutMapping("/{id}")
    public VehiculoDTO actualizar(@PathVariable Long id, @Valid @RequestBody VehiculoDTO dto) {
        return vehiculoService.actualizar(id, dto);
    }

    @PatchMapping("/{id}/kilometraje")
    public VehiculoDTO actualizarKilometraje(
            @PathVariable Long id,
            @Valid @RequestBody ActualizarKilometrajeDTO dto) {
        return vehiculoService.actualizarKilometraje(id, dto.getKilometrajeActual());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        vehiculoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}

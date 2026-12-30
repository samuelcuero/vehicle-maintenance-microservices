package com.samuelcuero.mototaller.facturacion.controllers;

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
import com.samuelcuero.mototaller.facturacion.dto.FacturaDTO;
import com.samuelcuero.mototaller.facturacion.dto.ReferenciaFacturaDTO;
import com.samuelcuero.mototaller.facturacion.services.FacturaService;

@RestController
@RequestMapping("/api/v1/facturas")
public class FacturaRestController {

    private final FacturaService facturaService;

    public FacturaRestController(FacturaService facturaService) {
        this.facturaService = facturaService;
    }

    @GetMapping
    public List<FacturaDTO> listar(@RequestParam(required = false) String filtro) {
        if (filtro != null && !filtro.isBlank()) {
            return facturaService.buscar(filtro);
        }
        return facturaService.listar();
    }

    @GetMapping("/referencias")
    public ReferenciaFacturaDTO consultarReferencias(
            @RequestParam(required = false) Long clienteId,
            @RequestParam(required = false) Long vehiculoId,
            @RequestParam(required = false) Long mecanicoId,
            @RequestParam(required = false) Long productoId,
            @RequestParam(required = false) Long tipoServicioId) {
        return facturaService.consultarReferencias(
                clienteId, vehiculoId, mecanicoId, productoId, tipoServicioId);
    }

    @GetMapping("/numero/{numeroFactura}")
    public FacturaDTO obtenerPorNumero(@PathVariable String numeroFactura) {
        return facturaService.buscarPorNumero(numeroFactura);
    }

    @GetMapping("/{id}")
    public FacturaDTO obtener(@PathVariable Long id) {
        return facturaService.buscarPorId(id);
    }

    @PostMapping
    public ResponseEntity<FacturaDTO> crear(@Valid @RequestBody FacturaDTO dto) {
        dto.setFacturaId(null);
        FacturaDTO creada = facturaService.guardar(dto);
        return ResponseEntity
                .created(URI.create("/api/v1/facturas/" + creada.getFacturaId()))
                .body(creada);
    }

    @PutMapping("/{id}")
    public FacturaDTO actualizar(@PathVariable Long id, @Valid @RequestBody FacturaDTO dto) {
        return facturaService.actualizar(id, dto);
    }

    @PostMapping("/{id}/reintentar-sincronizacion")
    public FacturaDTO reintentarSincronizacion(@PathVariable Long id) {
        return facturaService.reintentarSincronizacion(id);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        facturaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}

package com.samuelcuero.mototaller.clientes.controllers;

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
import com.samuelcuero.mototaller.clientes.dto.ClienteDTO;
import com.samuelcuero.mototaller.clientes.services.ClienteService;

@RestController
@RequestMapping("/api/v1/clientes")
public class ClienteRestController {

    private final ClienteService clienteService;

    public ClienteRestController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    @GetMapping
    public List<ClienteDTO> listar(@RequestParam(required = false) String filtro) {
        if (filtro != null && !filtro.isBlank()) {
            return clienteService.buscar(filtro);
        }
        return clienteService.listar();
    }

    @GetMapping("/{id}")
    public ClienteDTO obtener(@PathVariable Long id) {
        return clienteService.buscarPorId(id);
    }

    @GetMapping("/documento/{numeroDocumento}")
    public ClienteDTO obtenerPorDocumento(@PathVariable String numeroDocumento) {
        return clienteService.buscarPorDocumento(numeroDocumento);
    }

    @PostMapping
    public ResponseEntity<ClienteDTO> crear(@Valid @RequestBody ClienteDTO dto) {
        dto.setClienteId(null);
        ClienteDTO creado = clienteService.guardar(dto);
        return ResponseEntity
                .created(URI.create("/api/v1/clientes/" + creado.getClienteId()))
                .body(creado);
    }

    @PutMapping("/{id}")
    public ClienteDTO actualizar(@PathVariable Long id, @Valid @RequestBody ClienteDTO dto) {
        return clienteService.actualizar(id, dto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        clienteService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}

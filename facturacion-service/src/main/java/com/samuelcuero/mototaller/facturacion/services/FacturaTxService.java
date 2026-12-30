package com.samuelcuero.mototaller.facturacion.services;

import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.samuelcuero.mototaller.facturacion.dto.FacturaDTO;
import com.samuelcuero.mototaller.facturacion.dto.ReferenciaFacturaDTO;
import com.samuelcuero.mototaller.facturacion.exceptions.RecursoNoEncontradoException;
import com.samuelcuero.mototaller.facturacion.exceptions.RegistroDuplicadoException;
import com.samuelcuero.mototaller.facturacion.mappers.FacturaMapper;
import com.samuelcuero.mototaller.facturacion.models.DetalleFactura;
import com.samuelcuero.mototaller.facturacion.models.Factura;
import com.samuelcuero.mototaller.facturacion.repository.DetalleFacturaRepository;
import com.samuelcuero.mototaller.facturacion.repository.FacturaRepository;

/**
 * Maneja exclusivamente las transacciones locales sobre el esquema mototaller_facturacion.
 * Las llamadas HTTP a otros microservicios se ejecutan fuera de estas transacciones.
 */
@Service
@Transactional
public class FacturaTxService {

    private final FacturaRepository repository;
    private final DetalleFacturaRepository detalleRepository;
    private final FacturaMapper mapper;

    public FacturaTxService(
            FacturaRepository repository,
            DetalleFacturaRepository detalleRepository,
            FacturaMapper mapper) {
        this.repository = repository;
        this.detalleRepository = detalleRepository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public List<FacturaDTO> listar() {
        return repository.listarResumen().stream()
                .map(f -> mapper.toDTO(f, false))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<FacturaDTO> buscar(String filtro) {
        String valor = filtro == null ? "" : filtro.trim();
        return repository.buscarResumen(valor).stream()
                .map(f -> mapper.toDTO(f, false))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public FacturaDTO buscarPorId(Long id) {
        return mapper.toDTO(obtenerConDetalles(id), true);
    }

    @Transactional(readOnly = true)
    public FacturaDTO buscarPorNumero(String numeroFactura) {
        String limpio = numeroFactura != null ? numeroFactura.trim() : "";
        Factura entity = repository.buscarPorNumeroConDetalles(limpio)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontró la factura con número " + limpio + "."));
        return mapper.toDTO(entity, true);
    }

    @Transactional(readOnly = true)
    public void verificarNumeroDisponibleParaCrear(String numeroFactura) {
        if (repository.existsByNumeroFacturaIgnoreCase(numeroFactura)) {
            throw new RegistroDuplicadoException(
                    "numeroFactura", "Ya existe una factura registrada con ese número.");
        }
    }

    @Transactional(readOnly = true)
    public void verificarExistenciaYNumeroParaActualizar(Long id, String numeroFactura) {
        obtenerConDetalles(id);
        if (repository.existsByNumeroFacturaIgnoreCaseAndFacturaIdNot(numeroFactura, id)) {
            throw new RegistroDuplicadoException(
                    "numeroFactura", "Otra factura ya utiliza ese número.");
        }
    }

    public FacturaDTO guardarNuevaLocal(Factura nueva) {
        if (repository.existsByNumeroFacturaIgnoreCase(nueva.getNumeroFactura())) {
            throw new RegistroDuplicadoException(
                    "numeroFactura", "Ya existe una factura registrada con ese número.");
        }
        Factura guardada = repository.saveAndFlush(nueva);
        return mapper.toDTO(guardada, true);
    }

    public FacturaDTO actualizarLocal(Long id, Factura calculada) {
        Factura existente = obtenerConDetalles(id);
        if (repository.existsByNumeroFacturaIgnoreCaseAndFacturaIdNot(calculada.getNumeroFactura(), id)) {
            throw new RegistroDuplicadoException(
                    "numeroFactura", "Otra factura ya utiliza ese número.");
        }
        existente.limpiarDetalles();
        repository.flush();

        existente.setNumeroFactura(calculada.getNumeroFactura());
        existente.setClienteId(calculada.getClienteId());
        existente.setClienteNombre(calculada.getClienteNombre());
        existente.setClienteDocumento(calculada.getClienteDocumento());
        existente.setVehiculoId(calculada.getVehiculoId());
        existente.setVehiculoPlaca(calculada.getVehiculoPlaca());
        existente.setVehiculoDescripcion(calculada.getVehiculoDescripcion());
        existente.setMecanicoId(calculada.getMecanicoId());
        existente.setMecanicoNombre(calculada.getMecanicoNombre());
        existente.setKilometrajeAtencion(calculada.getKilometrajeAtencion());
        existente.setInventarioSincronizado(calculada.isInventarioSincronizado());
        existente.setEstadoSincronizacion(calculada.getEstadoSincronizacion());
        existente.setDetalleSincronizacion(calculada.getDetalleSincronizacion());
        existente.setFechaFactura(calculada.getFechaFactura());
        existente.setObservacion(calculada.getObservacion());
        existente.setEstado(calculada.getEstado());
        existente.setSubtotal(calculada.getSubtotal());
        existente.setIva(calculada.getIva());
        existente.setTotal(calculada.getTotal());

        for (DetalleFactura det : calculada.getDetalles()) {
            DetalleFactura copia = new DetalleFactura();
            copia.setTipoItem(det.getTipoItem());
            copia.setTipoServicioId(det.getTipoServicioId());
            copia.setProductoId(det.getProductoId());
            copia.setCatalogoNombre(det.getCatalogoNombre());
            copia.setDescripcion(det.getDescripcion());
            copia.setCantidad(det.getCantidad());
            copia.setValorUnitario(det.getValorUnitario());
            copia.setSubtotal(det.getSubtotal());
            existente.agregarDetalle(copia);
        }

        Factura actualizada = repository.saveAndFlush(existente);
        return mapper.toDTO(actualizada, true);
    }

    public FacturaDTO marcarInventarioSincronizado(Long facturaId, boolean sincronizado) {
        Factura factura = obtenerConDetalles(facturaId);
        factura.setInventarioSincronizado(sincronizado);
        return mapper.toDTO(repository.saveAndFlush(factura), true);
    }

    public FacturaDTO marcarSincronizado(Long facturaId) {
        Factura factura = obtenerConDetalles(facturaId);
        factura.setEstadoSincronizacion(Factura.SYNC_SINCRONIZADO);
        factura.setDetalleSincronizacion(null);
        return mapper.toDTO(repository.saveAndFlush(factura), true);
    }

    public FacturaDTO marcarPendienteSincronizacion(Long facturaId, String motivo) {
        Factura factura = obtenerConDetalles(facturaId);
        factura.setEstadoSincronizacion(Factura.SYNC_PENDIENTE);
        String texto = motivo != null ? motivo.trim() : "Pendiente actualizar kilometraje del vehículo.";
        if (texto.length() > 300) {
            texto = texto.substring(0, 300);
        }
        factura.setDetalleSincronizacion(texto);
        return mapper.toDTO(repository.saveAndFlush(factura), true);
    }

    public void eliminarLocal(Long id) {
        Factura factura = obtenerConDetalles(id);
        repository.delete(factura);
        repository.flush();
    }

    @Transactional(readOnly = true)
    public ReferenciaFacturaDTO consultarReferencias(
            Long clienteId,
            Long vehiculoId,
            Long mecanicoId,
            Long productoId,
            Long tipoServicioId) {
        long total = 0;
        String criterio = "ninguno";
        if (clienteId != null) {
            total = repository.countByClienteId(clienteId);
            criterio = "clienteId=" + clienteId;
        } else if (vehiculoId != null) {
            total = repository.countByVehiculoId(vehiculoId);
            criterio = "vehiculoId=" + vehiculoId;
        } else if (mecanicoId != null) {
            total = repository.countByMecanicoId(mecanicoId);
            criterio = "mecanicoId=" + mecanicoId;
        } else if (productoId != null) {
            total = detalleRepository.countByProductoId(productoId);
            criterio = "productoId=" + productoId;
        } else if (tipoServicioId != null) {
            total = detalleRepository.countByTipoServicioId(tipoServicioId);
            criterio = "tipoServicioId=" + tipoServicioId;
        }
        return new ReferenciaFacturaDTO(
                total > 0,
                total,
                "Consulta de referencias en facturacion-service para " + criterio);
    }

    private Factura obtenerConDetalles(Long id) {
        return repository.buscarPorIdConDetalles(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontró la factura con identificador " + id + "."));
    }
}

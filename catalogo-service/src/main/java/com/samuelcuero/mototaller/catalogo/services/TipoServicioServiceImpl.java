package com.samuelcuero.mototaller.catalogo.services;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.samuelcuero.mototaller.catalogo.clients.FacturacionReferenciaClient;
import com.samuelcuero.mototaller.catalogo.dto.TipoServicioDTO;
import com.samuelcuero.mototaller.catalogo.exceptions.RecursoNoEncontradoException;
import com.samuelcuero.mototaller.catalogo.exceptions.ReferenciaExternaException;
import com.samuelcuero.mototaller.catalogo.exceptions.RegistroDuplicadoException;
import com.samuelcuero.mototaller.catalogo.exceptions.ReglaNegocioException;
import com.samuelcuero.mototaller.catalogo.mappers.TipoServicioMapper;
import com.samuelcuero.mototaller.catalogo.models.TipoServicio;
import com.samuelcuero.mototaller.catalogo.repository.TipoServicioRepository;

@Service
@Transactional
public class TipoServicioServiceImpl implements TipoServicioService {

    private final TipoServicioRepository repository;
    private final FacturacionReferenciaClient facturacionClient;
    private final TipoServicioMapper mapper;

    public TipoServicioServiceImpl(
            TipoServicioRepository repository,
            FacturacionReferenciaClient facturacionClient,
            TipoServicioMapper mapper) {
        this.repository = repository;
        this.facturacionClient = facturacionClient;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<TipoServicioDTO> listar() {
        return repository.findAll().stream()
                .map(mapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<TipoServicioDTO> buscar(String filtro) {
        String valor = filtro == null ? "" : filtro.trim();
        return repository.findByNombreContainingIgnoreCaseOrDescripcionContainingIgnoreCase(valor, valor)
                .stream()
                .map(mapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public TipoServicioDTO buscarPorId(Long id) {
        return mapper.toDTO(obtener(id));
    }

    @Override
    @Transactional(readOnly = true)
    public TipoServicioDTO buscarPorNombre(String nombre) {
        String limpio = nombre != null ? nombre.trim() : "";
        TipoServicio entity = repository.findByNombreIgnoreCase(limpio)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontró el tipo de servicio con nombre '" + limpio + "'."));
        return mapper.toDTO(entity);
    }

    @Override
    public TipoServicioDTO guardar(TipoServicioDTO dto) {
        validarPrecio(dto);
        String nombre = dto.getNombre() != null ? dto.getNombre().trim() : "";
        if (repository.existsByNombreIgnoreCase(nombre)) {
            throw new RegistroDuplicadoException(
                    "nombre", "Ya existe un tipo de servicio registrado con ese nombre.");
        }
        TipoServicio entity = mapper.toEntity(dto);
        if (entity.getEstado() == null) {
            entity.setEstado(Boolean.TRUE);
        }
        return mapper.toDTO(repository.saveAndFlush(entity));
    }

    @Override
    public TipoServicioDTO actualizar(Long id, TipoServicioDTO dto) {
        TipoServicio entity = obtener(id);
        validarPrecio(dto);
        String nombre = dto.getNombre() != null ? dto.getNombre().trim() : "";
        if (repository.existsByNombreIgnoreCaseAndTipoServicioIdNot(nombre, id)) {
            throw new RegistroDuplicadoException(
                    "nombre", "Otro tipo de servicio ya utiliza ese nombre.");
        }
        mapper.actualizarEntity(entity, dto);
        return mapper.toDTO(repository.saveAndFlush(entity));
    }

    @Override
    public void eliminar(Long id) {
        TipoServicio entity = obtener(id);
        if (facturacionClient.tipoServicioTieneFacturas(id)) {
            throw new ReferenciaExternaException(
                    "No se puede eliminar el tipo de servicio porque está usado en facturas registradas. "
                            + "Puede cambiar su estado a Inactivo.");
        }
        repository.delete(entity);
        repository.flush();
    }

    private void validarPrecio(TipoServicioDTO dto) {
        if (dto.getPrecioBase() == null || dto.getPrecioBase().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ReglaNegocioException("precioBase", "El precio base debe ser mayor que cero.");
        }
    }

    private TipoServicio obtener(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontró el tipo de servicio con identificador " + id + "."));
    }
}

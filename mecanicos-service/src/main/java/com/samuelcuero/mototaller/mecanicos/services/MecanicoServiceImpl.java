package com.samuelcuero.mototaller.mecanicos.services;

import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.samuelcuero.mototaller.mecanicos.clients.FacturacionReferenciaClient;
import com.samuelcuero.mototaller.mecanicos.dto.MecanicoDTO;
import com.samuelcuero.mototaller.mecanicos.exceptions.RecursoNoEncontradoException;
import com.samuelcuero.mototaller.mecanicos.exceptions.ReferenciaExternaException;
import com.samuelcuero.mototaller.mecanicos.exceptions.RegistroDuplicadoException;
import com.samuelcuero.mototaller.mecanicos.mappers.MecanicoMapper;
import com.samuelcuero.mototaller.mecanicos.models.Mecanico;
import com.samuelcuero.mototaller.mecanicos.repository.MecanicoRepository;

@Service
@Transactional
public class MecanicoServiceImpl implements MecanicoService {

    private final MecanicoRepository repository;
    private final FacturacionReferenciaClient facturacionClient;
    private final MecanicoMapper mapper;

    public MecanicoServiceImpl(
            MecanicoRepository repository,
            FacturacionReferenciaClient facturacionClient,
            MecanicoMapper mapper) {
        this.repository = repository;
        this.facturacionClient = facturacionClient;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<MecanicoDTO> listar() {
        return repository.findAll().stream()
                .map(mapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<MecanicoDTO> buscar(String filtro) {
        String valor = filtro == null ? "" : filtro.trim();
        return repository
                .findByNumeroDocumentoContainingIgnoreCaseOrNombresContainingIgnoreCaseOrApellidosContainingIgnoreCaseOrEspecialidadContainingIgnoreCase(
                        valor, valor, valor, valor)
                .stream()
                .map(mapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public MecanicoDTO buscarPorId(Long id) {
        return mapper.toDTO(obtener(id));
    }

    @Override
    @Transactional(readOnly = true)
    public MecanicoDTO buscarPorDocumento(String numeroDocumento) {
        String doc = numeroDocumento != null ? numeroDocumento.trim() : "";
        Mecanico entity = repository.findByNumeroDocumentoIgnoreCase(doc)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontró mecánico con documento " + doc + "."));
        return mapper.toDTO(entity);
    }

    @Override
    public MecanicoDTO guardar(MecanicoDTO dto) {
        String documento = dto.getNumeroDocumento() != null ? dto.getNumeroDocumento().trim() : "";
        if (repository.existsByNumeroDocumentoIgnoreCase(documento)) {
            throw new RegistroDuplicadoException(
                    "numeroDocumento", "Ya existe un mecánico registrado con ese número de documento.");
        }
        Mecanico entity = mapper.toEntity(dto);
        if (entity.getEstado() == null) {
            entity.setEstado(Boolean.TRUE);
        }
        return mapper.toDTO(repository.saveAndFlush(entity));
    }

    @Override
    public MecanicoDTO actualizar(Long id, MecanicoDTO dto) {
        Mecanico entity = obtener(id);
        String documento = dto.getNumeroDocumento() != null ? dto.getNumeroDocumento().trim() : "";
        if (repository.existsByNumeroDocumentoIgnoreCaseAndMecanicoIdNot(documento, id)) {
            throw new RegistroDuplicadoException(
                    "numeroDocumento", "Otro mecánico ya utiliza ese número de documento.");
        }
        mapper.actualizarEntity(entity, dto);
        return mapper.toDTO(repository.saveAndFlush(entity));
    }

    @Override
    public void eliminar(Long id) {
        Mecanico entity = obtener(id);
        if (facturacionClient.mecanicoTieneFacturas(id)) {
            throw new ReferenciaExternaException(
                    "No se puede eliminar el mecánico porque tiene facturas asociadas. "
                            + "Puede editarlo y cambiar su estado a Inactivo.");
        }
        repository.delete(entity);
        repository.flush();
    }

    private Mecanico obtener(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontró el mecánico con identificador " + id + "."));
    }
}

package com.samuelcuero.mototaller.clientes.services;

import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.samuelcuero.mototaller.clientes.clients.FacturacionReferenciaClient;
import com.samuelcuero.mototaller.clientes.dto.ClienteDTO;
import com.samuelcuero.mototaller.clientes.exceptions.RecursoNoEncontradoException;
import com.samuelcuero.mototaller.clientes.exceptions.ReferenciaExternaException;
import com.samuelcuero.mototaller.clientes.exceptions.RegistroDuplicadoException;
import com.samuelcuero.mototaller.clientes.mappers.ClienteMapper;
import com.samuelcuero.mototaller.clientes.models.Cliente;
import com.samuelcuero.mototaller.clientes.repository.ClienteRepository;
import com.samuelcuero.mototaller.clientes.repository.VehiculoRepository;

@Service
@Transactional
public class ClienteServiceImpl implements ClienteService {

    private final ClienteRepository repository;
    private final VehiculoRepository vehiculoRepository;
    private final FacturacionReferenciaClient facturacionClient;
    private final ClienteMapper mapper;

    public ClienteServiceImpl(
            ClienteRepository repository,
            VehiculoRepository vehiculoRepository,
            FacturacionReferenciaClient facturacionClient,
            ClienteMapper mapper) {
        this.repository = repository;
        this.vehiculoRepository = vehiculoRepository;
        this.facturacionClient = facturacionClient;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClienteDTO> listar() {
        return repository.findAll().stream()
                .map(mapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClienteDTO> buscar(String filtro) {
        String valor = filtro == null ? "" : filtro.trim();
        return repository
                .findByNumeroDocumentoContainingIgnoreCaseOrNombresContainingIgnoreCase(valor, valor)
                .stream()
                .map(mapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public ClienteDTO buscarPorId(Long id) {
        return mapper.toDTO(obtener(id));
    }

    @Override
    @Transactional(readOnly = true)
    public ClienteDTO buscarPorDocumento(String numeroDocumento) {
        String doc = numeroDocumento != null ? numeroDocumento.trim() : "";
        Cliente entity = repository.findByNumeroDocumentoIgnoreCase(doc)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontró cliente con documento " + doc + "."));
        return mapper.toDTO(entity);
    }

    @Override
    public ClienteDTO guardar(ClienteDTO dto) {
        String documento = dto.getNumeroDocumento() != null ? dto.getNumeroDocumento().trim() : "";
        if (repository.existsByNumeroDocumentoIgnoreCase(documento)) {
            throw new RegistroDuplicadoException(
                    "numeroDocumento", "Ya existe un cliente registrado con ese número de documento.");
        }
        Cliente entity = mapper.toEntity(dto);
        if (entity.getEstado() == null) {
            entity.setEstado(Boolean.TRUE);
        }
        return mapper.toDTO(repository.saveAndFlush(entity));
    }

    @Override
    public ClienteDTO actualizar(Long id, ClienteDTO dto) {
        Cliente entity = obtener(id);
        String documento = dto.getNumeroDocumento() != null ? dto.getNumeroDocumento().trim() : "";
        if (repository.existsByNumeroDocumentoIgnoreCaseAndClienteIdNot(documento, id)) {
            throw new RegistroDuplicadoException(
                    "numeroDocumento", "Otro cliente ya utiliza ese número de documento.");
        }
        mapper.actualizarEntity(entity, dto);
        return mapper.toDTO(repository.saveAndFlush(entity));
    }

    @Override
    public void eliminar(Long id) {
        Cliente entity = obtener(id);
        if (vehiculoRepository.existsByCliente_ClienteId(id)) {
            throw new ReferenciaExternaException(
                    "No se puede eliminar el cliente porque tiene vehículos o facturas asociados. "
                            + "Puede editarlo y cambiar su estado a Inactivo.");
        }
        if (facturacionClient.clienteTieneFacturas(id)) {
            throw new ReferenciaExternaException(
                    "No se puede eliminar el cliente porque tiene vehículos o facturas asociados. "
                            + "Puede editarlo y cambiar su estado a Inactivo.");
        }
        repository.delete(entity);
        repository.flush();
    }

    private Cliente obtener(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontró el cliente con identificador " + id + "."));
    }
}

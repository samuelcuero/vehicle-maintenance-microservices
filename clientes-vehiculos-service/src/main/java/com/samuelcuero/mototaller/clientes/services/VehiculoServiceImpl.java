package com.samuelcuero.mototaller.clientes.services;

import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.samuelcuero.mototaller.clientes.clients.FacturacionReferenciaClient;
import com.samuelcuero.mototaller.clientes.dto.VehiculoDTO;
import com.samuelcuero.mototaller.clientes.exceptions.RecursoNoEncontradoException;
import com.samuelcuero.mototaller.clientes.exceptions.ReferenciaExternaException;
import com.samuelcuero.mototaller.clientes.exceptions.RegistroDuplicadoException;
import com.samuelcuero.mototaller.clientes.exceptions.ReglaNegocioException;
import com.samuelcuero.mototaller.clientes.mappers.VehiculoMapper;
import com.samuelcuero.mototaller.clientes.models.Cliente;
import com.samuelcuero.mototaller.clientes.models.Vehiculo;
import com.samuelcuero.mototaller.clientes.repository.ClienteRepository;
import com.samuelcuero.mototaller.clientes.repository.VehiculoRepository;

@Service
@Transactional
public class VehiculoServiceImpl implements VehiculoService {

    private final VehiculoRepository repository;
    private final ClienteRepository clienteRepository;
    private final FacturacionReferenciaClient facturacionClient;
    private final VehiculoMapper mapper;

    public VehiculoServiceImpl(
            VehiculoRepository repository,
            ClienteRepository clienteRepository,
            FacturacionReferenciaClient facturacionClient,
            VehiculoMapper mapper) {
        this.repository = repository;
        this.clienteRepository = clienteRepository;
        this.facturacionClient = facturacionClient;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculoDTO> listar() {
        return repository.listarConCliente().stream()
                .map(mapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculoDTO> listarPorCliente(Long clienteId) {
        return repository.listarPorCliente(clienteId).stream()
                .map(mapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<VehiculoDTO> buscar(String filtro) {
        String valor = filtro == null ? "" : filtro.trim();
        return repository.buscarConCliente(valor).stream()
                .map(mapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public VehiculoDTO buscarPorId(Long id) {
        return mapper.toDTO(obtener(id));
    }

    @Override
    @Transactional(readOnly = true)
    public VehiculoDTO buscarPorPlaca(String placa) {
        String limpia = placa != null ? placa.trim().toUpperCase() : "";
        Vehiculo entity = repository.buscarPorPlacaConCliente(limpia)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontró el vehículo con placa " + limpia + "."));
        return mapper.toDTO(entity);
    }

    @Override
    public VehiculoDTO guardar(VehiculoDTO dto) {
        Cliente cliente = obtenerClienteRelacionado(dto.getClienteId());
        String placa = dto.getPlaca() != null ? dto.getPlaca().trim().toUpperCase() : "";
        if (repository.existsByPlacaIgnoreCase(placa)) {
            throw new RegistroDuplicadoException("placa", "Ya existe un vehículo registrado con esa placa.");
        }
        Vehiculo entity = mapper.toEntity(dto, cliente);
        if (entity.getEstado() == null) {
            entity.setEstado(Boolean.TRUE);
        }
        return mapper.toDTO(repository.saveAndFlush(entity));
    }

    @Override
    public VehiculoDTO actualizar(Long id, VehiculoDTO dto) {
        Vehiculo entity = obtener(id);
        Cliente cliente = obtenerClienteRelacionado(dto.getClienteId());
        String placa = dto.getPlaca() != null ? dto.getPlaca().trim().toUpperCase() : "";
        if (repository.existsByPlacaIgnoreCaseAndVehiculoIdNot(placa, id)) {
            throw new RegistroDuplicadoException("placa", "Otro vehículo ya utiliza esa placa.");
        }
        mapper.actualizarEntity(entity, dto, cliente);
        return mapper.toDTO(repository.saveAndFlush(entity));
    }

    @Override
    public VehiculoDTO actualizarKilometraje(Long id, Integer nuevoKilometraje) {
        if (nuevoKilometraje == null || nuevoKilometraje < 0) {
            throw new ReglaNegocioException(
                    "kilometrajeActual", "El kilometraje actual debe ser mayor o igual a cero.");
        }
        Vehiculo entity = obtener(id);
        Integer actual = entity.getKilometrajeActual() != null ? entity.getKilometrajeActual() : 0;
        if (nuevoKilometraje.equals(actual)) {
            // Idempotente: si se reintenta la sincronización con el mismo valor, retorna sin error.
            return mapper.toDTO(entity);
        }
        if (nuevoKilometraje < actual) {
            throw new ReglaNegocioException(
                    "kilometrajeActual",
                    "El nuevo kilometraje (" + nuevoKilometraje
                            + " km) no puede ser menor que el kilometraje actual registrado (" + actual + " km).");
        }
        entity.setKilometrajeActual(nuevoKilometraje);
        return mapper.toDTO(repository.saveAndFlush(entity));
    }

    @Override
    public void eliminar(Long id) {
        Vehiculo entity = obtener(id);
        if (facturacionClient.vehiculoTieneFacturas(id)) {
            throw new ReferenciaExternaException(
                    "No se puede eliminar el vehículo porque tiene facturas asociadas. "
                            + "Puede cambiar su estado a Inactivo.");
        }
        repository.delete(entity);
        repository.flush();
    }

    private Cliente obtenerClienteRelacionado(Long clienteId) {
        if (clienteId == null) {
            throw new ReglaNegocioException("clienteId", "Debe seleccionar un cliente existente.");
        }
        return clienteRepository.findById(clienteId)
                .orElseThrow(() -> new ReglaNegocioException(
                        "clienteId", "El cliente seleccionado no existe en el sistema."));
    }

    private Vehiculo obtener(Long id) {
        return repository.buscarPorIdConCliente(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontró el vehículo con identificador " + id + "."));
    }
}

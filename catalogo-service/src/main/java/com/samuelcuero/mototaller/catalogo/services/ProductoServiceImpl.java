package com.samuelcuero.mototaller.catalogo.services;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.samuelcuero.mototaller.catalogo.clients.FacturacionReferenciaClient;
import com.samuelcuero.mototaller.catalogo.dto.AjusteStockItemDTO;
import com.samuelcuero.mototaller.catalogo.dto.ProductoDTO;
import com.samuelcuero.mototaller.catalogo.exceptions.RecursoNoEncontradoException;
import com.samuelcuero.mototaller.catalogo.exceptions.ReferenciaExternaException;
import com.samuelcuero.mototaller.catalogo.exceptions.RegistroDuplicadoException;
import com.samuelcuero.mototaller.catalogo.exceptions.ReglaNegocioException;
import com.samuelcuero.mototaller.catalogo.mappers.ProductoMapper;
import com.samuelcuero.mototaller.catalogo.models.Producto;
import com.samuelcuero.mototaller.catalogo.repository.ProductoRepository;

@Service
@Transactional
public class ProductoServiceImpl implements ProductoService {

    private final ProductoRepository repository;
    private final FacturacionReferenciaClient facturacionClient;
    private final ProductoMapper mapper;

    public ProductoServiceImpl(
            ProductoRepository repository,
            FacturacionReferenciaClient facturacionClient,
            ProductoMapper mapper) {
        this.repository = repository;
        this.facturacionClient = facturacionClient;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductoDTO> listar() {
        return repository.findAll().stream()
                .map(mapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductoDTO> buscar(String filtro) {
        String valor = filtro == null ? "" : filtro.trim();
        return repository.findByCodigoContainingIgnoreCaseOrNombreContainingIgnoreCase(valor, valor)
                .stream()
                .map(mapper::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public ProductoDTO buscarPorId(Long id) {
        return mapper.toDTO(obtener(id));
    }

    @Override
    @Transactional(readOnly = true)
    public ProductoDTO buscarPorCodigo(String codigo) {
        String limpio = codigo != null ? codigo.trim() : "";
        Producto entity = repository.findByCodigoIgnoreCase(limpio)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontró el producto con código " + limpio + "."));
        return mapper.toDTO(entity);
    }

    @Override
    public ProductoDTO guardar(ProductoDTO dto) {
        validarSaldosYValores(dto);
        String codigo = dto.getCodigo() != null ? dto.getCodigo().trim() : "";
        if (repository.existsByCodigoIgnoreCase(codigo)) {
            throw new RegistroDuplicadoException(
                    "codigo", "Ya existe un producto registrado con ese código.");
        }
        Producto entity = mapper.toEntity(dto);
        if (entity.getEstado() == null || entity.getEstado().isBlank()) {
            entity.setEstado("ACTIVO");
        }
        return mapper.toDTO(repository.saveAndFlush(entity));
    }

    @Override
    public ProductoDTO actualizar(Long id, ProductoDTO dto) {
        Producto entity = obtener(id);
        validarSaldosYValores(dto);
        String codigo = dto.getCodigo() != null ? dto.getCodigo().trim() : "";
        if (repository.existsByCodigoIgnoreCaseAndProductoIdNot(codigo, id)) {
            throw new RegistroDuplicadoException(
                    "codigo", "Otro producto ya utiliza ese código.");
        }
        mapper.actualizarEntity(entity, dto);
        return mapper.toDTO(repository.saveAndFlush(entity));
    }

    @Override
    public List<ProductoDTO> ajustarStockLote(List<AjusteStockItemDTO> ajustes) {
        if (ajustes == null || ajustes.isEmpty()) {
            return List.of();
        }
        Map<Long, BigDecimal> deltasPorProducto = new LinkedHashMap<>();
        for (AjusteStockItemDTO item : ajustes) {
            if (item == null || item.productoId() == null) {
                throw new ReglaNegocioException(
                        "ajustes", "Cada movimiento de stock debe indicar un producto válido.");
            }
            if (item.cantidadDelta() == null || !Double.isFinite(item.cantidadDelta())) {
                throw new ReglaNegocioException(
                        "ajustes", "La cantidad de ajuste debe ser un número válido.");
            }
            BigDecimal delta = BigDecimal.valueOf(item.cantidadDelta()).setScale(2, RoundingMode.HALF_UP);
            if (delta.compareTo(BigDecimal.ZERO) == 0) {
                continue;
            }
            deltasPorProducto.merge(item.productoId(), delta, BigDecimal::add);
        }

        if (deltasPorProducto.isEmpty()) {
            return List.of();
        }

        List<Producto> actualizados = new ArrayList<>();
        for (Map.Entry<Long, BigDecimal> entry : deltasPorProducto.entrySet()) {
            Producto producto = obtener(entry.getKey());
            BigDecimal delta = entry.getValue();
            if (delta.compareTo(BigDecimal.ZERO) == 0) {
                continue;
            }
            if (delta.compareTo(BigDecimal.ZERO) < 0 && !"ACTIVO".equalsIgnoreCase(producto.getEstado())) {
                throw new ReglaNegocioException(
                        "stockActual",
                        "El producto '" + producto.getNombre() + "' está inactivo y no admite salidas de stock.");
            }
            BigDecimal actual = BigDecimal.valueOf(producto.getStockActual() != null ? producto.getStockActual() : 0.0)
                    .setScale(2, RoundingMode.HALF_UP);
            BigDecimal nuevo = actual.add(delta).setScale(2, RoundingMode.HALF_UP);
            if (nuevo.compareTo(BigDecimal.ZERO) < 0) {
                throw new ReglaNegocioException(
                        "stockActual",
                        "Stock insuficiente para '" + producto.getNombre()
                                + "'. Disponible: " + actual.toPlainString()
                                + ", requerido: " + delta.abs().toPlainString() + ".");
            }
            producto.setStockActual(nuevo.doubleValue());
            actualizados.add(producto);
        }

        repository.saveAllAndFlush(actualizados);
        return actualizados.stream().map(mapper::toDTO).collect(Collectors.toList());
    }

    @Override
    public void eliminar(Long id) {
        Producto entity = obtener(id);
        if (facturacionClient.productoTieneFacturas(id)) {
            throw new ReferenciaExternaException(
                    "No se puede eliminar el producto porque está referenciado en detalles de facturas. "
                            + "Puede cambiar su estado a INACTIVO.");
        }
        repository.delete(entity);
        repository.flush();
    }

    private void validarSaldosYValores(ProductoDTO dto) {
        if (dto.getPrecio() == null || dto.getPrecio() <= 0) {
            throw new ReglaNegocioException("precio", "El precio del producto debe ser mayor que cero.");
        }
        if (dto.getStockActual() == null || dto.getStockActual() < 0) {
            throw new ReglaNegocioException("stockActual", "El stock actual no puede ser negativo.");
        }
        if (dto.getSaldoMinimo() == null || dto.getSaldoMinimo() < 0) {
            throw new ReglaNegocioException("saldoMinimo", "El saldo mínimo no puede ser negativo.");
        }
        if (dto.getSaldoMaximo() == null || dto.getSaldoMaximo() < 0) {
            throw new ReglaNegocioException("saldoMaximo", "El saldo máximo no puede ser negativo.");
        }
        if (dto.getSaldoMaximo() < dto.getSaldoMinimo()) {
            throw new ReglaNegocioException(
                    "saldoMaximo", "El saldo máximo debe ser mayor o igual al saldo mínimo.");
        }
    }

    private Producto obtener(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontró el producto con identificador " + id + "."));
    }
}

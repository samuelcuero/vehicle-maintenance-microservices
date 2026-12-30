package com.samuelcuero.mototaller.facturacion.services;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import com.samuelcuero.mototaller.facturacion.clients.CatalogoClient;
import com.samuelcuero.mototaller.facturacion.clients.ClientesVehiculosClient;
import com.samuelcuero.mototaller.facturacion.clients.MecanicosClient;
import com.samuelcuero.mototaller.facturacion.dto.CatalogosRemotosDTO.AjusteStockItemDTO;
import com.samuelcuero.mototaller.facturacion.dto.CatalogosRemotosDTO.ClienteRemotoDTO;
import com.samuelcuero.mototaller.facturacion.dto.CatalogosRemotosDTO.MecanicoRemotoDTO;
import com.samuelcuero.mototaller.facturacion.dto.CatalogosRemotosDTO.ProductoRemotoDTO;
import com.samuelcuero.mototaller.facturacion.dto.CatalogosRemotosDTO.TipoServicioRemotoDTO;
import com.samuelcuero.mototaller.facturacion.dto.CatalogosRemotosDTO.VehiculoRemotoDTO;
import com.samuelcuero.mototaller.facturacion.dto.DetalleFacturaDTO;
import com.samuelcuero.mototaller.facturacion.dto.FacturaDTO;
import com.samuelcuero.mototaller.facturacion.dto.ReferenciaFacturaDTO;
import com.samuelcuero.mototaller.facturacion.exceptions.ReglaNegocioException;
import com.samuelcuero.mototaller.facturacion.exceptions.ServicioDependienteException;
import com.samuelcuero.mototaller.facturacion.models.DetalleFactura;
import com.samuelcuero.mototaller.facturacion.models.Factura;

/**
 * Orquestador del flujo integrado de facturación:
 * 1. Valida por HTTP contra clientes-vehiculos (:8081), mecanicos (:8082) y catalogo (:8083),
 *    incluyendo verificación de existencias para los productos solicitados.
 * 2. Persiste la factura y sus detalles en una transacción local (mototaller_facturacion).
 * 3. Sincroniza efectos remotos (descuento de stock en :8083 y actualización de kilometraje en :8081).
 *    Ante un fallo parcial, conserva la factura con estado PENDIENTE_SINCRONIZACION y permite
 *    reintentar únicamente los pasos pendientes sin duplicar facturas ni dobles descuentos.
 */
@Service
public class FacturaServiceImpl implements FacturaService {

    public static final BigDecimal TARIFA_IVA = new BigDecimal("0.19");
    private static final Logger log = LoggerFactory.getLogger(FacturaServiceImpl.class);

    private final FacturaTxService txService;
    private final ClientesVehiculosClient clientesVehiculosClient;
    private final MecanicosClient mecanicosClient;
    private final CatalogoClient catalogoClient;

    public FacturaServiceImpl(
            FacturaTxService txService,
            ClientesVehiculosClient clientesVehiculosClient,
            MecanicosClient mecanicosClient,
            CatalogoClient catalogoClient) {
        this.txService = txService;
        this.clientesVehiculosClient = clientesVehiculosClient;
        this.mecanicosClient = mecanicosClient;
        this.catalogoClient = catalogoClient;
    }

    @Override
    public List<FacturaDTO> listar() {
        return txService.listar();
    }

    @Override
    public List<FacturaDTO> buscar(String filtro) {
        return txService.buscar(filtro);
    }

    @Override
    public FacturaDTO buscarPorId(Long id) {
        return txService.buscarPorId(id);
    }

    @Override
    public FacturaDTO buscarPorNumero(String numeroFactura) {
        return txService.buscarPorNumero(numeroFactura);
    }

    @Override
    public FacturaDTO guardar(FacturaDTO dto) {
        String numero = dto.getNumeroFactura() != null ? dto.getNumeroFactura().trim() : "";
        txService.verificarNumeroDisponibleParaCrear(numero);

        Factura calculada = construirYValidarRemotamente(dto, Map.of());
        FacturaDTO guardada = txService.guardarNuevaLocal(calculada);
        return sincronizarEfectosRemotosPostCommit(guardada);
    }

    @Override
    public FacturaDTO actualizar(Long id, FacturaDTO dto) {
        String numero = dto.getNumeroFactura() != null ? dto.getNumeroFactura().trim() : "";
        txService.verificarExistenciaYNumeroParaActualizar(id, numero);

        FacturaDTO anterior = txService.buscarPorId(id);
        Map<Long, BigDecimal> consumoPrevio = anterior.isInventarioSincronizado()
                ? consumoPorProductoDto(anterior.getDetalles())
                : Map.of();

        Factura calculada = construirYValidarRemotamente(dto, consumoPrevio);
        Map<Long, BigDecimal> consumoNuevoObjetivo = esRegistrada(calculada.getEstado())
                ? consumoPorProducto(calculada.getDetalles())
                : Map.of();

        if (anterior.isInventarioSincronizado()) {
            List<AjusteStockItemDTO> deltasNetos = calcularAjustesNetos(consumoPrevio, consumoNuevoObjetivo);
            if (!deltasNetos.isEmpty()) {
                catalogoClient.ajustarStockLote(deltasNetos);
            }
            calculada.setInventarioSincronizado(!consumoNuevoObjetivo.isEmpty());
            boolean necesitaKm = calculada.getKilometrajeAtencion() != null;
            calculada.setEstadoSincronizacion(
                    necesitaKm
                            ? Factura.SYNC_PENDIENTE
                            : (!consumoNuevoObjetivo.isEmpty() ? Factura.SYNC_SINCRONIZADO : Factura.SYNC_NO_APLICA));
            FacturaDTO actualizada;
            try {
                actualizada = txService.actualizarLocal(id, calculada);
            } catch (RuntimeException ex) {
                if (!deltasNetos.isEmpty()) {
                    try {
                        catalogoClient.ajustarStockLote(invertirAjustes(deltasNetos));
                    } catch (RuntimeException compEx) {
                        log.error("No se pudo compensar ajuste de stock para factura {}: {}",
                                numero, compEx.getMessage());
                    }
                }
                throw ex;
            }
            return sincronizarKilometrajeSolo(actualizada);
        }

        FacturaDTO actualizada = txService.actualizarLocal(id, calculada);
        return sincronizarEfectosRemotosPostCommit(actualizada);
    }

    @Override
    public FacturaDTO reintentarSincronizacion(Long id) {
        FacturaDTO factura = txService.buscarPorId(id);
        Map<Long, BigDecimal> consumo = consumoPorProductoDto(factura.getDetalles());
        boolean necesitaStock = esRegistrada(factura.getEstado())
                && !consumo.isEmpty()
                && !factura.isInventarioSincronizado();
        boolean necesitaKm = factura.getKilometrajeAtencion() != null;

        if (!necesitaStock && !necesitaKm) {
            return factura;
        }

        try {
            if (necesitaStock) {
                catalogoClient.ajustarStockLote(construirAjustes(consumo, true));
                txService.marcarInventarioSincronizado(id, true);
            }
            if (necesitaKm) {
                clientesVehiculosClient.actualizarKilometrajeVehiculo(
                        factura.getVehiculoId(), factura.getKilometrajeAtencion());
            }
            return txService.marcarSincronizado(id);
        } catch (ServicioDependienteException | ReglaNegocioException ex) {
            txService.marcarPendienteSincronizacion(id, ex.getMessage());
            throw ex;
        }
    }

    @Override
    public void eliminar(Long id) {
        FacturaDTO factura = txService.buscarPorId(id);
        List<AjusteStockItemDTO> restituciones = factura.isInventarioSincronizado()
                ? construirAjustes(consumoPorProductoDto(factura.getDetalles()), false)
                : List.of();

        if (!restituciones.isEmpty()) {
            catalogoClient.ajustarStockLote(restituciones);
        }
        try {
            txService.eliminarLocal(id);
        } catch (RuntimeException ex) {
            if (!restituciones.isEmpty()) {
                try {
                    catalogoClient.ajustarStockLote(invertirAjustes(restituciones));
                } catch (RuntimeException compEx) {
                    log.error("No se pudo revertir restitución de stock al fallar eliminación de factura {}: {}",
                            factura.getNumeroFactura(), compEx.getMessage());
                }
            }
            throw ex;
        }
    }

    @Override
    public ReferenciaFacturaDTO consultarReferencias(
            Long clienteId,
            Long vehiculoId,
            Long mecanicoId,
            Long productoId,
            Long tipoServicioId) {
        return txService.consultarReferencias(
                clienteId, vehiculoId, mecanicoId, productoId, tipoServicioId);
    }

    private FacturaDTO sincronizarEfectosRemotosPostCommit(FacturaDTO persistida) {
        Map<Long, BigDecimal> consumo = consumoPorProductoDto(persistida.getDetalles());
        boolean necesitaStock = esRegistrada(persistida.getEstado())
                && !consumo.isEmpty()
                && !persistida.isInventarioSincronizado();
        boolean necesitaKm = persistida.getKilometrajeAtencion() != null;

        if (!necesitaStock && !necesitaKm) {
            return persistida;
        }

        List<String> errores = new ArrayList<>();

        if (necesitaStock) {
            try {
                catalogoClient.ajustarStockLote(construirAjustes(consumo, true));
                txService.marcarInventarioSincronizado(persistida.getFacturaId(), true);
            } catch (ServicioDependienteException | ReglaNegocioException ex) {
                log.warn("Fallo parcial al descontar stock para factura {}: {}",
                        persistida.getNumeroFactura(), ex.getMessage());
                errores.add("Inventario pendiente: " + ex.getMessage());
            }
        }

        if (necesitaKm) {
            try {
                clientesVehiculosClient.actualizarKilometrajeVehiculo(
                        persistida.getVehiculoId(), persistida.getKilometrajeAtencion());
            } catch (ServicioDependienteException | ReglaNegocioException ex) {
                log.warn("Fallo parcial al sincronizar kilometraje para factura {}: {}",
                        persistida.getNumeroFactura(), ex.getMessage());
                errores.add("Kilometraje pendiente: " + ex.getMessage());
            }
        }

        if (errores.isEmpty()) {
            return txService.marcarSincronizado(persistida.getFacturaId());
        }
        return txService.marcarPendienteSincronizacion(
                persistida.getFacturaId(),
                "Factura guardada localmente, pendiente sincronizar: " + String.join(" | ", errores));
    }

    private FacturaDTO sincronizarKilometrajeSolo(FacturaDTO persistida) {
        if (persistida.getKilometrajeAtencion() == null) {
            return persistida;
        }
        try {
            clientesVehiculosClient.actualizarKilometrajeVehiculo(
                    persistida.getVehiculoId(), persistida.getKilometrajeAtencion());
            return txService.marcarSincronizado(persistida.getFacturaId());
        } catch (ServicioDependienteException | ReglaNegocioException ex) {
            log.warn("Fallo parcial al sincronizar kilometraje para factura {}: {}",
                    persistida.getNumeroFactura(), ex.getMessage());
            return txService.marcarPendienteSincronizacion(
                    persistida.getFacturaId(),
                    "Factura actualizada localmente, pendiente actualizar kilometraje: " + ex.getMessage());
        }
    }

    private Factura construirYValidarRemotamente(
            FacturaDTO dto,
            Map<Long, BigDecimal> consumoPrevioYaDescontado) {
        ClienteRemotoDTO cliente = clientesVehiculosClient.obtenerCliente(dto.getClienteId());
        VehiculoRemotoDTO vehiculo = clientesVehiculosClient.obtenerVehiculo(dto.getVehiculoId());

        if (!vehiculo.clienteId().equals(cliente.clienteId())) {
            throw new ReglaNegocioException(
                    "vehiculoId", "El vehículo seleccionado no pertenece al cliente indicado.");
        }

        if (dto.getKilometrajeAtencion() != null) {
            int actual = vehiculo.kilometrajeActual() != null ? vehiculo.kilometrajeActual() : 0;
            if (dto.getKilometrajeAtencion() < actual) {
                throw new ReglaNegocioException(
                        "kilometrajeAtencion",
                        "El kilometraje en la atención (" + dto.getKilometrajeAtencion()
                                + " km) no puede ser menor que el kilometraje actual del vehículo ("
                                + actual + " km).");
            }
        }

        MecanicoRemotoDTO mecanico = mecanicosClient.obtenerMecanico(dto.getMecanicoId());

        String estadoFinal = (dto.getEstado() != null && !dto.getEstado().isBlank())
                ? dto.getEstado().trim().toUpperCase()
                : "REGISTRADA";

        List<DetalleFacturaDTO> filasRecibidas = dto.getDetalles() != null
                ? dto.getDetalles()
                : List.of();

        List<DetalleFactura> detallesValidos = new ArrayList<>();
        Map<Long, ProductoRemotoDTO> productosConsultados = new LinkedHashMap<>();
        Map<Long, BigDecimal> cantidadesProductos = new LinkedHashMap<>();
        BigDecimal sumaSubtotales = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

        int indice = 0;
        for (DetalleFacturaDTO fila : filasRecibidas) {
            indice++;
            if (esFilaCompletamenteVacia(fila)) {
                continue;
            }
            DetalleFactura detalle = construirDetalleValidado(fila, indice, productosConsultados);
            if ("PRODUCTO".equals(detalle.getTipoItem()) && detalle.getProductoId() != null) {
                cantidadesProductos.merge(detalle.getProductoId(), detalle.getCantidad(), BigDecimal::add);
            }
            sumaSubtotales = sumaSubtotales.add(detalle.getSubtotal());
            detallesValidos.add(detalle);
        }

        if (detallesValidos.isEmpty()) {
            throw new ReglaNegocioException(
                    "La factura debe incluir al menos un ítem de detalle válido.");
        }

        if (esRegistrada(estadoFinal)) {
            validarDisponibilidadStock(cantidadesProductos, consumoPrevioYaDescontado, productosConsultados);
        }

        BigDecimal iva = sumaSubtotales.multiply(TARIFA_IVA).setScale(2, RoundingMode.HALF_UP);
        BigDecimal total = sumaSubtotales.add(iva).setScale(2, RoundingMode.HALF_UP);

        Factura factura = new Factura();
        factura.setNumeroFactura(dto.getNumeroFactura().trim());
        factura.setClienteId(cliente.clienteId());
        factura.setClienteNombre(cliente.nombres());
        factura.setClienteDocumento(cliente.tipoDocumento() + " " + cliente.numeroDocumento());

        factura.setVehiculoId(vehiculo.vehiculoId());
        factura.setVehiculoPlaca(vehiculo.placa());
        String linea = (vehiculo.linea() != null && !vehiculo.linea().isBlank())
                ? " " + vehiculo.linea()
                : "";
        factura.setVehiculoDescripcion(vehiculo.placa() + " - " + vehiculo.marca() + linea);

        factura.setMecanicoId(mecanico.mecanicoId());
        factura.setMecanicoNombre(mecanico.nombres() + " " + mecanico.apellidos());

        boolean requiereSync = dto.getKilometrajeAtencion() != null
                || (esRegistrada(estadoFinal) && !cantidadesProductos.isEmpty());

        factura.setKilometrajeAtencion(dto.getKilometrajeAtencion());
        factura.setInventarioSincronizado(false);
        factura.setEstadoSincronizacion(
                requiereSync ? Factura.SYNC_PENDIENTE : Factura.SYNC_NO_APLICA);
        factura.setDetalleSincronizacion(null);

        factura.setFechaFactura(dto.getFechaFactura() != null ? dto.getFechaFactura() : LocalDateTime.now());
        factura.setObservacion(trimOrNull(dto.getObservacion()));
        factura.setEstado(estadoFinal);
        factura.setSubtotal(sumaSubtotales);
        factura.setIva(iva);
        factura.setTotal(total);

        for (DetalleFactura det : detallesValidos) {
            factura.agregarDetalle(det);
        }
        return factura;
    }

    private void validarDisponibilidadStock(
            Map<Long, BigDecimal> cantidadesSolicitadas,
            Map<Long, BigDecimal> consumoPrevioYaDescontado,
            Map<Long, ProductoRemotoDTO> productosConsultados) {
        for (Map.Entry<Long, BigDecimal> entry : cantidadesSolicitadas.entrySet()) {
            Long productoId = entry.getKey();
            BigDecimal solicitado = entry.getValue();
            BigDecimal previo = consumoPrevioYaDescontado.getOrDefault(productoId, BigDecimal.ZERO);
            BigDecimal adicional = solicitado.subtract(previo);
            if (adicional.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            ProductoRemotoDTO producto = productosConsultados.get(productoId);
            if (producto.estado() != null && !"ACTIVO".equalsIgnoreCase(producto.estado())) {
                throw new ReglaNegocioException(
                        "El producto '" + producto.nombre() + "' está inactivo y no se puede facturar.");
            }
            BigDecimal disponible = BigDecimal.valueOf(
                    producto.stockActual() != null ? producto.stockActual() : 0.0)
                    .setScale(2, RoundingMode.HALF_UP);
            if (disponible.compareTo(adicional) < 0) {
                throw new ReglaNegocioException(
                        "Stock insuficiente para '" + producto.nombre()
                                + "'. Disponible: " + disponible.toPlainString()
                                + ", requerido adicional: " + adicional.toPlainString() + ".");
            }
        }
    }

    private DetalleFactura construirDetalleValidado(
            DetalleFacturaDTO fila,
            int numeroFila,
            Map<Long, ProductoRemotoDTO> cacheProductos) {
        String tipo = fila.getTipoItem() != null ? fila.getTipoItem().trim().toUpperCase() : "";
        if (!"PRODUCTO".equals(tipo) && !"SERVICIO".equals(tipo)) {
            throw new ReglaNegocioException(
                    "El ítem #" + numeroFila + " debe indicar tipo PRODUCTO o SERVICIO.");
        }
        if (fila.getCantidad() == null || fila.getCantidad().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ReglaNegocioException(
                    "La cantidad del ítem #" + numeroFila + " debe ser mayor que cero.");
        }

        DetalleFactura detalle = new DetalleFactura();
        detalle.setTipoItem(tipo);

        BigDecimal valorUnitario = fila.getValorUnitario();
        String descripcion = trimOrNull(fila.getDescripcion());

        if ("PRODUCTO".equals(tipo)) {
            if (fila.getProductoId() == null) {
                throw new ReglaNegocioException(
                        "El ítem #" + numeroFila + " de tipo PRODUCTO debe seleccionar un producto válido.");
            }
            ProductoRemotoDTO producto = cacheProductos.computeIfAbsent(
                    fila.getProductoId(),
                    id -> catalogoClient.obtenerProducto(id, numeroFila));
            detalle.setProductoId(producto.productoId());
            detalle.setTipoServicioId(null);
            detalle.setCatalogoNombre(producto.nombre());
            if (descripcion == null) {
                descripcion = producto.nombre();
            }
            if (valorUnitario == null && producto.precio() != null) {
                valorUnitario = BigDecimal.valueOf(producto.precio());
            }
        } else {
            if (fila.getTipoServicioId() == null) {
                throw new ReglaNegocioException(
                        "El ítem #" + numeroFila + " de tipo SERVICIO debe seleccionar un tipo de servicio válido.");
            }
            TipoServicioRemotoDTO servicio =
                    catalogoClient.obtenerTipoServicio(fila.getTipoServicioId(), numeroFila);
            detalle.setTipoServicioId(servicio.tipoServicioId());
            detalle.setProductoId(null);
            detalle.setCatalogoNombre(servicio.nombre());
            if (descripcion == null) {
                descripcion = servicio.nombre();
            }
            if (valorUnitario == null && servicio.precioBase() != null) {
                valorUnitario = servicio.precioBase();
            }
        }

        if (valorUnitario == null || valorUnitario.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ReglaNegocioException(
                    "El valor unitario del ítem #" + numeroFila + " debe ser mayor que cero.");
        }
        if (descripcion != null && descripcion.length() > 300) {
            descripcion = descripcion.substring(0, 300);
        }

        BigDecimal cantidad = fila.getCantidad().setScale(2, RoundingMode.HALF_UP);
        BigDecimal unitario = valorUnitario.setScale(2, RoundingMode.HALF_UP);
        BigDecimal subtotal = cantidad.multiply(unitario).setScale(2, RoundingMode.HALF_UP);

        detalle.setDescripcion(descripcion);
        detalle.setCantidad(cantidad);
        detalle.setValorUnitario(unitario);
        detalle.setSubtotal(subtotal);
        return detalle;
    }

    private Map<Long, BigDecimal> consumoPorProducto(List<DetalleFactura> detalles) {
        Map<Long, BigDecimal> mapa = new LinkedHashMap<>();
        if (detalles == null) {
            return mapa;
        }
        for (DetalleFactura d : detalles) {
            if ("PRODUCTO".equalsIgnoreCase(d.getTipoItem()) && d.getProductoId() != null && d.getCantidad() != null) {
                mapa.merge(d.getProductoId(), d.getCantidad().setScale(2, RoundingMode.HALF_UP), BigDecimal::add);
            }
        }
        return mapa;
    }

    private Map<Long, BigDecimal> consumoPorProductoDto(List<DetalleFacturaDTO> detalles) {
        Map<Long, BigDecimal> mapa = new LinkedHashMap<>();
        if (detalles == null) {
            return mapa;
        }
        for (DetalleFacturaDTO d : detalles) {
            if ("PRODUCTO".equalsIgnoreCase(d.getTipoItem()) && d.getProductoId() != null && d.getCantidad() != null) {
                mapa.merge(d.getProductoId(), d.getCantidad().setScale(2, RoundingMode.HALF_UP), BigDecimal::add);
            }
        }
        return mapa;
    }

    private List<AjusteStockItemDTO> construirAjustes(Map<Long, BigDecimal> consumo, boolean descontar) {
        List<AjusteStockItemDTO> ajustes = new ArrayList<>();
        for (Map.Entry<Long, BigDecimal> entry : consumo.entrySet()) {
            BigDecimal qty = entry.getValue().setScale(2, RoundingMode.HALF_UP);
            if (qty.compareTo(BigDecimal.ZERO) > 0) {
                double delta = descontar ? qty.negate().doubleValue() : qty.doubleValue();
                ajustes.add(new AjusteStockItemDTO(entry.getKey(), delta));
            }
        }
        return ajustes;
    }

    private List<AjusteStockItemDTO> calcularAjustesNetos(
            Map<Long, BigDecimal> previo,
            Map<Long, BigDecimal> nuevo) {
        Set<Long> ids = new LinkedHashSet<>();
        ids.addAll(previo.keySet());
        ids.addAll(nuevo.keySet());
        List<AjusteStockItemDTO> ajustes = new ArrayList<>();
        for (Long id : ids) {
            BigDecimal oldQty = previo.getOrDefault(id, BigDecimal.ZERO);
            BigDecimal newQty = nuevo.getOrDefault(id, BigDecimal.ZERO);
            // delta = oldQty - newQty: si aumenta el consumo -> negativo (descuenta); si baja -> positivo (repone)
            BigDecimal delta = oldQty.subtract(newQty).setScale(2, RoundingMode.HALF_UP);
            if (delta.compareTo(BigDecimal.ZERO) != 0) {
                ajustes.add(new AjusteStockItemDTO(id, delta.doubleValue()));
            }
        }
        return ajustes;
    }

    private List<AjusteStockItemDTO> invertirAjustes(List<AjusteStockItemDTO> ajustes) {
        return ajustes.stream()
                .map(a -> new AjusteStockItemDTO(a.productoId(), -a.cantidadDelta()))
                .toList();
    }

    private boolean esRegistrada(String estado) {
        return estado == null || estado.isBlank() || "REGISTRADA".equalsIgnoreCase(estado);
    }

    private boolean esFilaCompletamenteVacia(DetalleFacturaDTO fila) {
        if (fila == null) {
            return true;
        }
        boolean sinTipo = fila.getTipoItem() == null || fila.getTipoItem().isBlank();
        boolean sinRefs = fila.getProductoId() == null && fila.getTipoServicioId() == null;
        boolean sinDesc = fila.getDescripcion() == null || fila.getDescripcion().isBlank();
        boolean sinCant = fila.getCantidad() == null;
        boolean sinValor = fila.getValorUnitario() == null;
        return sinTipo && sinRefs && sinDesc && sinCant && sinValor;
    }

    private String trimOrNull(String valor) {
        if (valor == null) {
            return null;
        }
        String limpio = valor.trim();
        return limpio.isEmpty() ? null : limpio;
    }
}

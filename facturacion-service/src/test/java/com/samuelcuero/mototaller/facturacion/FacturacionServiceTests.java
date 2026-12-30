package com.samuelcuero.mototaller.facturacion;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import com.samuelcuero.mototaller.facturacion.clients.CatalogoClient;
import com.samuelcuero.mototaller.facturacion.clients.ClientesVehiculosClient;
import com.samuelcuero.mototaller.facturacion.clients.MecanicosClient;
import com.samuelcuero.mototaller.facturacion.config.ApiKeyAuthFilter;
import com.samuelcuero.mototaller.facturacion.dto.CatalogosRemotosDTO.AjusteStockItemDTO;
import com.samuelcuero.mototaller.facturacion.dto.CatalogosRemotosDTO.ClienteRemotoDTO;
import com.samuelcuero.mototaller.facturacion.dto.CatalogosRemotosDTO.MecanicoRemotoDTO;
import com.samuelcuero.mototaller.facturacion.dto.CatalogosRemotosDTO.ProductoRemotoDTO;
import com.samuelcuero.mototaller.facturacion.dto.CatalogosRemotosDTO.TipoServicioRemotoDTO;
import com.samuelcuero.mototaller.facturacion.dto.CatalogosRemotosDTO.VehiculoRemotoDTO;
import com.samuelcuero.mototaller.facturacion.exceptions.ServicioDependienteException;
import com.samuelcuero.mototaller.facturacion.models.Factura;
import com.samuelcuero.mototaller.facturacion.repository.DetalleFacturaRepository;
import com.samuelcuero.mototaller.facturacion.repository.FacturaRepository;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:mototallerfacturacion;MODE=MariaDB;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.sql.init.mode=never",
        "mototaller.api.key=test-api-key"
})
@AutoConfigureMockMvc
class FacturacionServiceTests {

    private static final String API_KEY = "test-api-key";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private FacturaRepository facturaRepository;

    @Autowired
    private DetalleFacturaRepository detalleRepository;

    @MockitoBean
    private ClientesVehiculosClient clientesVehiculosClient;

    @MockitoBean
    private MecanicosClient mecanicosClient;

    @MockitoBean
    private CatalogoClient catalogoClient;

    @BeforeEach
    void limpiar() {
        detalleRepository.deleteAll();
        facturaRepository.deleteAll();
    }

    @Test
    void emisionFacturaCalculoBigDecimalStockFalloParcialYRecuperacion() throws Exception {
        when(clientesVehiculosClient.obtenerCliente(1L))
                .thenReturn(new ClienteRemotoDTO(1L, "CC", "900100", "Laura Mosquera", true));
        when(clientesVehiculosClient.obtenerCliente(2L))
                .thenReturn(new ClienteRemotoDTO(2L, "NIT", "800999", "Transportes del Sur", true));
        when(clientesVehiculosClient.obtenerVehiculo(10L))
                .thenReturn(new VehiculoRemotoDTO(10L, 1L, "KMN456", "Toyota", "Corolla", 18500, true));
        when(mecanicosClient.obtenerMecanico(5L))
                .thenReturn(new MecanicoRemotoDTO(5L, "Andrés", "Valencia", "Frenos", true));
        when(catalogoClient.obtenerProducto(100L, 1))
                .thenReturn(new ProductoRemotoDTO(100L, "PRD-01", "Filtro de aceite", 45000.0, 10.0, "ACTIVO"));
        when(catalogoClient.obtenerTipoServicio(200L, 2))
                .thenReturn(new TipoServicioRemotoDTO(200L, "Cambio de aceite", new BigDecimal("80000.00"), true));

        // 1. Rechazar si el vehículo no pertenece al cliente seleccionado
        String facturaClienteIncorrecto = """
                {
                  "numeroFactura": "FAC-1001",
                  "fechaFactura": "2026-10-29T10:30:00",
                  "clienteId": 2,
                  "vehiculoId": 10,
                  "mecanicoId": 5,
                  "detalles": [
                    { "tipoItem": "PRODUCTO", "productoId": 100, "cantidad": 1, "valorUnitario": 45000.00 }
                  ]
                }
                """;
        mockMvc.perform(post("/api/v1/facturas")
                        .header(ApiKeyAuthFilter.HEADER_API_KEY, API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(facturaClienteIncorrecto))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campo").value("vehiculoId"));

        // 2. Rechazar si se solicita más stock del disponible
        String facturaSinStock = """
                {
                  "numeroFactura": "FAC-1000",
                  "fechaFactura": "2026-10-29T10:30:00",
                  "clienteId": 1,
                  "vehiculoId": 10,
                  "mecanicoId": 5,
                  "detalles": [
                    { "tipoItem": "PRODUCTO", "productoId": 100, "cantidad": 25, "valorUnitario": 45000.00 }
                  ]
                }
                """;
        mockMvc.perform(post("/api/v1/facturas")
                        .header(ApiKeyAuthFilter.HEADER_API_KEY, API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(facturaSinStock))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("REGLA_NEGOCIO"));

        // 3. Simular fallo parcial: el descuento de stock SÍ sucede, pero PATCH de kilometraje falla
        when(clientesVehiculosClient.actualizarKilometrajeVehiculo(10L, 20000))
                .thenThrow(new ServicioDependienteException("Timeout en PATCH /vehiculos/10/kilometraje", null));

        String facturaValida = """
                {
                  "numeroFactura": "FAC-1001",
                  "fechaFactura": "2026-10-29T10:30:00",
                  "clienteId": 1,
                  "vehiculoId": 10,
                  "mecanicoId": 5,
                  "kilometrajeAtencion": 20000,
                  "observacion": "Mantenimiento 20.000 km",
                  "detalles": [
                    { "tipoItem": "PRODUCTO", "productoId": 100, "descripcion": "Filtro aceite", "cantidad": 2, "valorUnitario": 45000.00 },
                    { "tipoItem": "SERVICIO", "tipoServicioId": 200, "descripcion": "Mano de obra", "cantidad": 1, "valorUnitario": 80000.00 }
                  ]
                }
                """;

        mockMvc.perform(post("/api/v1/facturas")
                        .header(ApiKeyAuthFilter.HEADER_API_KEY, API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(facturaValida))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.subtotal").value(170000.00))
                .andExpect(jsonPath("$.iva").value(32300.00))
                .andExpect(jsonPath("$.total").value(202300.00))
                .andExpect(jsonPath("$.inventarioSincronizado").value(true))
                .andExpect(jsonPath("$.estadoSincronizacion").value(Factura.SYNC_PENDIENTE));

        verify(catalogoClient, times(1)).ajustarStockLote(List.of(new AjusteStockItemDTO(100L, -2.0)));
        Factura guardada = facturaRepository.findAll().get(0);

        // 4. Comprobación previa a reintento por número de factura
        mockMvc.perform(get("/api/v1/facturas/numero/FAC-1001")
                        .header(ApiKeyAuthFilter.HEADER_API_KEY, API_KEY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.facturaId").value(guardada.getFacturaId()));

        // 5. Endpoint de referencias para bloqueo de borrado en otros servicios
        mockMvc.perform(get("/api/v1/facturas/referencias").param("clienteId", "1")
                        .header(ApiKeyAuthFilter.HEADER_API_KEY, API_KEY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.referenciado").value(true))
                .andExpect(jsonPath("$.cantidad").value(1));

        // 6. Recuperación del fallo parcial sin duplicar factura NI volver a descontar stock
        doReturn(new VehiculoRemotoDTO(10L, 1L, "KMN456", "Toyota", "Corolla", 20000, true))
                .when(clientesVehiculosClient)
                .actualizarKilometrajeVehiculo(10L, 20000);

        mockMvc.perform(post("/api/v1/facturas/" + guardada.getFacturaId() + "/reintentar-sincronizacion")
                        .header(ApiKeyAuthFilter.HEADER_API_KEY, API_KEY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estadoSincronizacion").value(Factura.SYNC_SINCRONIZADO));

        assertThat(facturaRepository.count()).isEqualTo(1);
        verify(catalogoClient, times(1)).ajustarStockLote(anyList());

        // 7. Eliminar restituye el stock descontado y elimina encabezado + detalles
        mockMvc.perform(delete("/api/v1/facturas/" + guardada.getFacturaId())
                        .header(ApiKeyAuthFilter.HEADER_API_KEY, API_KEY))
                .andExpect(status().isNoContent());

        verify(catalogoClient, times(1)).ajustarStockLote(List.of(new AjusteStockItemDTO(100L, 2.0)));
        assertThat(facturaRepository.count()).isZero();
        assertThat(detalleRepository.count()).isZero();
    }
}

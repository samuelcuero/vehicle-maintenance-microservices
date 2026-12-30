package com.samuelcuero.mototaller.catalogo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import com.samuelcuero.mototaller.catalogo.clients.FacturacionReferenciaClient;
import com.samuelcuero.mototaller.catalogo.config.ApiKeyAuthFilter;
import com.samuelcuero.mototaller.catalogo.models.Producto;
import com.samuelcuero.mototaller.catalogo.models.TipoServicio;
import com.samuelcuero.mototaller.catalogo.repository.ProductoRepository;
import com.samuelcuero.mototaller.catalogo.repository.TipoServicioRepository;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:mototallercatalogo;MODE=MariaDB;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.sql.init.mode=never",
        "mototaller.api.key=test-api-key"
})
@AutoConfigureMockMvc
class CatalogoServiceTests {

    private static final String API_KEY = "test-api-key";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private TipoServicioRepository tipoServicioRepository;

    @MockitoBean
    private FacturacionReferenciaClient facturacionClient;

    @BeforeEach
    void limpiar() {
        productoRepository.deleteAll();
        tipoServicioRepository.deleteAll();
    }

    @Test
    void validacionSaldosProductoCrudTipoServicioYBloqueoBorrado() throws Exception {
        mockMvc.perform(get("/api/v1/productos"))
                .andExpect(status().isUnauthorized());

        // Saldo máximo menor que mínimo -> 400 REGLA_NEGOCIO
        String prodInvalido = """
                {
                  "codigo": "PRD-01",
                  "nombre": "Filtro de aceite",
                  "estado": "ACTIVO",
                  "categoria": "Filtros",
                  "unidadMedida": "UNIDAD",
                  "ubicacionAlmacen": "Bodega Principal",
                  "stockActual": 10.0,
                  "precio": 45000.0,
                  "saldoMinimo": 20.0,
                  "saldoMaximo": 5.0
                }
                """;
        mockMvc.perform(post("/api/v1/productos")
                        .header(ApiKeyAuthFilter.HEADER_API_KEY, API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(prodInvalido))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("REGLA_NEGOCIO"))
                .andExpect(jsonPath("$.campo").value("saldoMaximo"));

        String prodValido = """
                {
                  "codigo": "PRD-01",
                  "nombre": "Filtro de aceite sintético",
                  "estado": "ACTIVO",
                  "categoria": "Filtros",
                  "unidadMedida": "UNIDAD",
                  "ubicacionAlmacen": "Bodega Principal",
                  "stockActual": 10.0,
                  "precio": 45000.0,
                  "saldoMinimo": 5.0,
                  "saldoMaximo": 30.0
                }
                """;
        mockMvc.perform(post("/api/v1/productos")
                        .header(ApiKeyAuthFilter.HEADER_API_KEY, API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(prodValido))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.codigo").value("PRD-01"))
                .andExpect(jsonPath("$.stockActual").value(10.0));

        Producto prod = productoRepository.findAll().get(0);

        // Ajuste de stock: salida válida de 3 -> queda 7
        mockMvc.perform(post("/api/v1/productos/ajustar-stock")
                        .header(ApiKeyAuthFilter.HEADER_API_KEY, API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(String.format("[{\"productoId\": %d, \"cantidadDelta\": -3.0}]", prod.getProductoId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].stockActual").value(7.0));

        // Salida mayor al disponible -> 400 REGLA_NEGOCIO y sin modificar stock
        mockMvc.perform(post("/api/v1/productos/ajustar-stock")
                        .header(ApiKeyAuthFilter.HEADER_API_KEY, API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(String.format("[{\"productoId\": %d, \"cantidadDelta\": -15.0}]", prod.getProductoId())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("REGLA_NEGOCIO"))
                .andExpect(jsonPath("$.campo").value("stockActual"));
        assertThat(productoRepository.findById(prod.getProductoId()).orElseThrow().getStockActual()).isEqualTo(7.0);

        // Restitución de stock -> vuelve a 10
        mockMvc.perform(post("/api/v1/productos/ajustar-stock")
                        .header(ApiKeyAuthFilter.HEADER_API_KEY, API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(String.format("[{\"productoId\": %d, \"cantidadDelta\": 3.0}]", prod.getProductoId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].stockActual").value(10.0));

        String servicioValido = """
                {
                  "nombre": "Cambio de aceite y revisión",
                  "descripcion": "Servicio preventivo",
                  "precioBase": 80000.00,
                  "estado": true
                }
                """;
        mockMvc.perform(post("/api/v1/tipo-servicios")
                        .header(ApiKeyAuthFilter.HEADER_API_KEY, API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(servicioValido))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.precioBase").value(80000.00));

        TipoServicio srv = tipoServicioRepository.findAll().get(0);

        when(facturacionClient.productoTieneFacturas(prod.getProductoId())).thenReturn(true);
        mockMvc.perform(delete("/api/v1/productos/" + prod.getProductoId())
                        .header(ApiKeyAuthFilter.HEADER_API_KEY, API_KEY))
                .andExpect(status().isConflict());

        when(facturacionClient.tipoServicioTieneFacturas(srv.getTipoServicioId())).thenReturn(false);
        mockMvc.perform(delete("/api/v1/tipo-servicios/" + srv.getTipoServicioId())
                        .header(ApiKeyAuthFilter.HEADER_API_KEY, API_KEY))
                .andExpect(status().isNoContent());

        assertThat(productoRepository.count()).isEqualTo(1);
        assertThat(tipoServicioRepository.count()).isZero();
    }
}

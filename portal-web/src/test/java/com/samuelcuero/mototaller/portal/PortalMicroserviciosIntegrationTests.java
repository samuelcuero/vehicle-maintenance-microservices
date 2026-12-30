package com.samuelcuero.mototaller.portal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withResourceNotFound;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.math.BigDecimal;
import java.net.SocketTimeoutException;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import com.samuelcuero.mototaller.portal.clients.ApiErrorTranslator;
import com.samuelcuero.mototaller.portal.clients.FacturaRestServiceImpl;
import com.samuelcuero.mototaller.portal.dto.DetalleFacturaDTO;
import com.samuelcuero.mototaller.portal.dto.FacturaDTO;
import com.samuelcuero.mototaller.portal.services.ClienteService;
import com.samuelcuero.mototaller.portal.services.ComunicacionMicroservicioException;
import com.samuelcuero.mototaller.portal.services.FacturaService;
import com.samuelcuero.mototaller.portal.services.MecanicoService;
import com.samuelcuero.mototaller.portal.services.ProductoService;
import com.samuelcuero.mototaller.portal.services.RegistroDuplicadoException;
import com.samuelcuero.mototaller.portal.services.TipoServicioService;
import com.samuelcuero.mototaller.portal.services.VehiculoService;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:mototallerportalmvc;MODE=MariaDB;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.sql.init.mode=never"
})
@AutoConfigureMockMvc
class PortalMicroserviciosIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ApiErrorTranslator errorTranslator;

    @MockitoBean
    private ClienteService clienteService;

    @MockitoBean
    private VehiculoService vehiculoService;

    @MockitoBean
    private MecanicoService mecanicoService;

    @MockitoBean
    private ProductoService productoService;

    @MockitoBean
    private TipoServicioService tipoServicioService;

    @MockitoBean
    private FacturaService facturaService;

    @Test
    void manejoDeErroresDeComunicacionYDuplicadosEnVistasThymeleaf() throws Exception {
        // 1. Si un microservicio está caído en GET, muestra vista 503 comprensible
        when(clienteService.listar())
                .thenThrow(new ComunicacionMicroservicioException(
                        "clientes-vehiculos-service (:8081)",
                        "No fue posible comunicarse con clientes-vehiculos-service (:8081).",
                        null));

        mockMvc.perform(get("/clientes/").with(user("operador").roles("USER")))
                .andExpect(status().isServiceUnavailable())
                .andExpect(view().name("error/servicio-no-disponible"))
                .andExpect(content().string(containsString("clientes-vehiculos-service (:8081)")));

        // 2. Si ocurre 409 duplicado en POST, conserva datos del formulario y muestra mensaje en el campo
        when(clienteService.guardar(any()))
                .thenThrow(new RegistroDuplicadoException(
                        "numeroDocumento", "Ya existe un cliente registrado con ese número de documento."));

        mockMvc.perform(post("/clientes/crear")
                        .with(user("operador").roles("USER"))
                        .with(csrf())
                        .param("tipoDocumento", "CC")
                        .param("numeroDocumento", "111222")
                        .param("nombres", "Laura Demo")
                        .param("estado", "true"))
                .andExpect(status().isOk())
                .andExpect(view().name("clientes/crearCliente"))
                .andExpect(content().string(containsString("Ya existe un cliente registrado con ese número de documento.")))
                .andExpect(content().string(containsString("Laura Demo")));
    }

    @Test
    void flujoFacturaConFalloParcialAlertaAmarillaYBotonReintento() throws Exception {
        FacturaDTO respuestaParcial = new FacturaDTO();
        respuestaParcial.setFacturaId(99L);
        respuestaParcial.setNumeroFactura("FAC-2001");
        respuestaParcial.setClienteNombre("Laura Mosquera");
        respuestaParcial.setClienteDocumento("CC 1005112233");
        respuestaParcial.setVehiculoDescripcion("KMN456 - Toyota Corolla");
        respuestaParcial.setMecanicoNombre("Andrés Valencia");
        respuestaParcial.setKilometrajeAtencion(21500);
        respuestaParcial.setEstadoSincronizacion("PENDIENTE_SINCRONIZACION");
        respuestaParcial.setDetalleSincronizacion("Timeout al actualizar kilometraje en :8081");
        respuestaParcial.setFechaFactura(LocalDateTime.of(2026, 12, 16, 10, 0));
        respuestaParcial.setSubtotal(new BigDecimal("100000.00"));
        respuestaParcial.setIva(new BigDecimal("19000.00"));
        respuestaParcial.setTotal(new BigDecimal("119000.00"));
        respuestaParcial.setEstado("REGISTRADA");

        DetalleFacturaDTO det = new DetalleFacturaDTO();
        det.setTipoItem("SERVICIO");
        det.setTipoServicioNombre("Cambio de aceite");
        det.setDescripcion("Servicio preventivo");
        det.setCantidad(BigDecimal.ONE);
        det.setValorUnitario(new BigDecimal("100000.00"));
        det.setSubtotal(new BigDecimal("100000.00"));
        respuestaParcial.setDetalles(List.of(det));

        when(facturaService.guardar(any())).thenReturn(respuestaParcial);
        when(facturaService.buscarPorId(99L)).thenReturn(respuestaParcial);

        mockMvc.perform(post("/facturas/crear")
                        .with(user("operador").roles("USER"))
                        .with(csrf())
                        .param("numeroFactura", "FAC-2001")
                        .param("fechaFactura", "2026-12-16T10:00")
                        .param("clienteId", "1")
                        .param("vehiculoId", "1")
                        .param("mecanicoId", "1")
                        .param("kilometrajeAtencion", "21500")
                        .param("detalles[0].tipoItem", "SERVICIO")
                        .param("detalles[0].tipoServicioId", "1")
                        .param("detalles[0].cantidad", "1")
                        .param("detalles[0].valorUnitario", "100000.00"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/facturas/99"))
                .andExpect(flash().attribute("clase", "warning"));

        mockMvc.perform(get("/facturas/99").with(user("operador").roles("USER")))
                .andExpect(status().isOk())
                .andExpect(view().name("facturas/verFactura"))
                .andExpect(content().string(containsString("PENDIENTE_SINCRONIZACION")))
                .andExpect(content().string(containsString("Reintentar sincronización")));

        mockMvc.perform(post("/facturas/99/sincronizar-kilometraje")
                        .with(user("operador").roles("USER"))
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/facturas/99"))
                .andExpect(flash().attribute("clase", "success"));
    }

    @Test
    void dashboardMuestraIndicadoresYEstadoDeServiciosDeFormaResiliente() throws Exception {
        when(clienteService.listar()).thenReturn(List.of());
        when(vehiculoService.listar()).thenReturn(List.of());
        when(mecanicoService.listar()).thenThrow(new ComunicacionMicroservicioException(
                "mecanicos-service (:8082)", "Servicio caído", null));
        when(productoService.listar()).thenReturn(List.of());
        when(facturaService.listar()).thenReturn(List.of());

        mockMvc.perform(get("/modulos/").with(user("operador").roles("USER")))
                .andExpect(status().isOk())
                .andExpect(view().name("modulos/index"))
                .andExpect(content().string(containsString("Panel de control")))
                .andExpect(content().string(containsString("mecanicos :8082")))
                .andExpect(content().string(containsString("text-bg-danger")));
    }

    @Test
    void verificacionIdempotentePostTimeoutCompruebaSiFacturaYaSeEjecuto() {
        RestClient.Builder builder = RestClient.builder().baseUrl("http://localhost:8084");
        MockRestServiceServer mockServer = MockRestServiceServer.bindTo(builder).build();

        FacturaRestServiceImpl adapter = new FacturaRestServiceImpl(builder.build(), errorTranslator);

        // Escenario 1: POST sufre Read Timeout, pero la consulta previa a reintento confirma que SÍ se persistió
        mockServer.expect(requestTo("http://localhost:8084/api/v1/facturas"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(request -> {
                    throw new ResourceAccessException("Read timed out", new SocketTimeoutException("Read timed out"));
                });

        mockServer.expect(requestTo("http://localhost:8084/api/v1/facturas/numero/FAC-9001"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(
                        "{\"facturaId\":77,\"numeroFactura\":\"FAC-9001\",\"estado\":\"REGISTRADA\"}",
                        MediaType.APPLICATION_JSON));

        FacturaDTO envio = new FacturaDTO();
        envio.setNumeroFactura("FAC-9001");
        FacturaDTO confirmada = adapter.guardar(envio);
        assertThat(confirmada.getFacturaId()).isEqualTo(77L);
        mockServer.verify();

        // Escenario 2: POST sufre Timeout y la consulta GET confirma 404 (no se ejecutó) -> lanza excepción de red
        mockServer.reset();
        mockServer.expect(requestTo("http://localhost:8084/api/v1/facturas"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(request -> {
                    throw new ResourceAccessException("Read timed out", new SocketTimeoutException("Read timed out"));
                });
        mockServer.expect(requestTo("http://localhost:8084/api/v1/facturas/numero/FAC-9002"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withResourceNotFound());

        FacturaDTO envioNoPersistido = new FacturaDTO();
        envioNoPersistido.setNumeroFactura("FAC-9002");
        org.assertj.core.api.Assertions.assertThatThrownBy(() -> adapter.guardar(envioNoPersistido))
                .isInstanceOf(ComunicacionMicroservicioException.class);
        mockServer.verify();
    }
}

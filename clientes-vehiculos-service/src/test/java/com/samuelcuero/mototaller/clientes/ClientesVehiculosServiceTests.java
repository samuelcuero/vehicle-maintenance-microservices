package com.samuelcuero.mototaller.clientes;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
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
import com.samuelcuero.mototaller.clientes.clients.FacturacionReferenciaClient;
import com.samuelcuero.mototaller.clientes.config.ApiKeyAuthFilter;
import com.samuelcuero.mototaller.clientes.exceptions.ServicioDependienteException;
import com.samuelcuero.mototaller.clientes.models.Cliente;
import com.samuelcuero.mototaller.clientes.models.Vehiculo;
import com.samuelcuero.mototaller.clientes.repository.ClienteRepository;
import com.samuelcuero.mototaller.clientes.repository.VehiculoRepository;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:mototallerclientes;MODE=MariaDB;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.sql.init.mode=never",
        "mototaller.api.key=test-api-key"
})
@AutoConfigureMockMvc
class ClientesVehiculosServiceTests {

    private static final String API_KEY = "test-api-key";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private VehiculoRepository vehiculoRepository;

    @MockitoBean
    private FacturacionReferenciaClient facturacionClient;

    @BeforeEach
    void limpiar() {
        vehiculoRepository.deleteAll();
        clienteRepository.deleteAll();
    }

    @Test
    void healthEsPublicoYApiExigeClave() throws Exception {
        mockMvc.perform(get("/api/v1/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("UP"));

        mockMvc.perform(get("/api/v1/clientes"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.codigo").value("NO_AUTORIZADO"));
    }

    @Test
    void crudClientesRelacionJpaInternaVehiculoKilometrajeIdempotenteYBloqueoBorrado() throws Exception {
        // 1. Crear cliente
        String jsonCliente = """
                {
                  "tipoDocumento": "CC",
                  "numeroDocumento": "111222333",
                  "nombres": "Carlos Riascos",
                  "telefono": "3150001122",
                  "correo": "carlos@mototaller.local",
                  "direccion": "Av. Principal 45-12",
                  "estado": true
                }
                """;
        mockMvc.perform(post("/api/v1/clientes")
                        .header(ApiKeyAuthFilter.HEADER_API_KEY, API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonCliente))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombres").value("Carlos Riascos"));

        Cliente cliente = clienteRepository.findAll().get(0);

        // Duplicado devuelve 409 con campo numeroDocumento
        mockMvc.perform(post("/api/v1/clientes")
                        .header(ApiKeyAuthFilter.HEADER_API_KEY, API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonCliente))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("REGISTRO_DUPLICADO"))
                .andExpect(jsonPath("$.campo").value("numeroDocumento"));

        // 2. Crear vehículo con relación JPA interna hacia Cliente
        String jsonVehiculo = String.format("""
                {
                  "clienteId": %d,
                  "placa": "kmn456",
                  "marca": "Toyota",
                  "linea": "Corolla",
                  "modelo": "XEI",
                  "color": "Plata",
                  "anio": 2023,
                  "kilometrajeActual": 18500,
                  "estado": true
                }
                """, cliente.getClienteId());

        mockMvc.perform(post("/api/v1/vehiculos")
                        .header(ApiKeyAuthFilter.HEADER_API_KEY, API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonVehiculo))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.placa").value("KMN456"))
                .andExpect(jsonPath("$.clienteNombre").value("Carlos Riascos"));

        Vehiculo vehiculo = vehiculoRepository.findAll().get(0);

        // 3. Actualizar kilometraje y verificar idempotencia y rechazo si disminuye
        mockMvc.perform(patch("/api/v1/vehiculos/" + vehiculo.getVehiculoId() + "/kilometraje")
                        .header(ApiKeyAuthFilter.HEADER_API_KEY, API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"kilometrajeActual\": 20500}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.kilometrajeActual").value(20500));

        // Reintento idempotente con el mismo kilometraje devuelve 200 OK
        mockMvc.perform(patch("/api/v1/vehiculos/" + vehiculo.getVehiculoId() + "/kilometraje")
                        .header(ApiKeyAuthFilter.HEADER_API_KEY, API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"kilometrajeActual\": 20500}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.kilometrajeActual").value(20500));

        // Disminuir kilometraje devuelve 400
        mockMvc.perform(patch("/api/v1/vehiculos/" + vehiculo.getVehiculoId() + "/kilometraje")
                        .header(ApiKeyAuthFilter.HEADER_API_KEY, API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"kilometrajeActual\": 19000}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("REGLA_NEGOCIO"));

        // 4. Impedir borrado de cliente con vehículo local (409)
        mockMvc.perform(delete("/api/v1/clientes/" + cliente.getClienteId())
                        .header(ApiKeyAuthFilter.HEADER_API_KEY, API_KEY))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("INTEGRIDAD_REFERENCIAL"));

        // 5. Impedir borrado de vehículo si facturacion-service reporta facturas (409)
        when(facturacionClient.vehiculoTieneFacturas(vehiculo.getVehiculoId())).thenReturn(true);
        mockMvc.perform(delete("/api/v1/vehiculos/" + vehiculo.getVehiculoId())
                        .header(ApiKeyAuthFilter.HEADER_API_KEY, API_KEY))
                .andExpect(status().isConflict())
                .andExpect(content().string(containsString("facturas asociadas")));

        // 6. Fail-safe 503 si facturacion-service no responde al intentar eliminar
        when(facturacionClient.vehiculoTieneFacturas(vehiculo.getVehiculoId()))
                .thenThrow(new ServicioDependienteException("facturacion-service no disponible", null));
        mockMvc.perform(delete("/api/v1/vehiculos/" + vehiculo.getVehiculoId())
                        .header(ApiKeyAuthFilter.HEADER_API_KEY, API_KEY))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.codigo").value("SERVICIO_DEPENDIENTE_NO_DISPONIBLE"));

        assertThat(vehiculoRepository.existsById(vehiculo.getVehiculoId())).isTrue();
    }
}

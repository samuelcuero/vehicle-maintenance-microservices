package com.samuelcuero.mototaller.mecanicos;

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
import com.samuelcuero.mototaller.mecanicos.clients.FacturacionReferenciaClient;
import com.samuelcuero.mototaller.mecanicos.config.ApiKeyAuthFilter;
import com.samuelcuero.mototaller.mecanicos.models.Mecanico;
import com.samuelcuero.mototaller.mecanicos.repository.MecanicoRepository;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:mototallermecanicos;MODE=MariaDB;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.sql.init.mode=never",
        "mototaller.api.key=test-api-key"
})
@AutoConfigureMockMvc
class MecanicosServiceTests {

    private static final String API_KEY = "test-api-key";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MecanicoRepository repository;

    @MockitoBean
    private FacturacionReferenciaClient facturacionClient;

    @BeforeEach
    void limpiar() {
        repository.deleteAll();
    }

    @Test
    void crudMecanicosProteccionApiKeyYBloqueoConFacturas() throws Exception {
        mockMvc.perform(get("/api/v1/mecanicos"))
                .andExpect(status().isUnauthorized());

        String json = """
                {
                  "tipoDocumento": "CC",
                  "numeroDocumento": "778899",
                  "nombres": "Andrés",
                  "apellidos": "Valencia",
                  "telefono": "3105556677",
                  "correo": "andres@taller.local",
                  "especialidad": "Sincronización y Frenos",
                  "estado": true
                }
                """;

        mockMvc.perform(post("/api/v1/mecanicos")
                        .header(ApiKeyAuthFilter.HEADER_API_KEY, API_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.especialidad").value("Sincronización y Frenos"));

        Mecanico guardado = repository.findAll().get(0);

        mockMvc.perform(get("/api/v1/mecanicos").param("filtro", "Frenos")
                        .header(ApiKeyAuthFilter.HEADER_API_KEY, API_KEY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombres").value("Andrés"));

        when(facturacionClient.mecanicoTieneFacturas(guardado.getMecanicoId())).thenReturn(true);
        mockMvc.perform(delete("/api/v1/mecanicos/" + guardado.getMecanicoId())
                        .header(ApiKeyAuthFilter.HEADER_API_KEY, API_KEY))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("INTEGRIDAD_REFERENCIAL"));

        when(facturacionClient.mecanicoTieneFacturas(guardado.getMecanicoId())).thenReturn(false);
        mockMvc.perform(delete("/api/v1/mecanicos/" + guardado.getMecanicoId())
                        .header(ApiKeyAuthFilter.HEADER_API_KEY, API_KEY))
                .andExpect(status().isNoContent());

        assertThat(repository.count()).isZero();
    }
}

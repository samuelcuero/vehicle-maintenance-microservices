package com.samuelcuero.mototaller.portal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import com.samuelcuero.mototaller.portal.dto.RegistroUsuarioDto;
import com.samuelcuero.mototaller.portal.models.Rol;
import com.samuelcuero.mototaller.portal.repository.RolRepository;
import com.samuelcuero.mototaller.portal.repository.UsuarioRepository;
import com.samuelcuero.mototaller.portal.services.UsuarioService;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:mototallerportalauth;MODE=MariaDB;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.sql.init.mode=never"
})
@AutoConfigureMockMvc
class PortalAuthTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private RolRepository rolRepository;

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void cuentaDemoInicializadaYPaginasProtegidasConCsrf() throws Exception {
        assertThat(usuarioRepository.existsByLogin("operador")).isTrue();

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("home"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Bienvenido al sistema")));

        for (String ruta : new String[]{
                "/principal", "/modulos/", "/clientes/", "/mecanicos/",
                "/productos/", "/tipo-servicios/", "/vehiculos/", "/facturas/"}) {
            mockMvc.perform(get(ruta))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/login"));
        }
    }

    @Test
    void registroLoginConSesionYLogout() throws Exception {
        rolRepository.findByNombre("ROLE_USER")
                .orElseGet(() -> rolRepository.save(new Rol("ROLE_USER")));

        mockMvc.perform(post("/registro").with(csrf())
                        .param("login", "registro1")
                        .param("nombre", "Ana")
                        .param("apellido", "Prueba")
                        .param("email", "ana.prueba@mototaller.local")
                        .param("password", "ClaveSegura123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/registro?exito"))
                .andExpect(flash().attribute("registroExitoso", true));

        var usuario = usuarioRepository.findByLoginWithRoles("registro1").orElseThrow();
        assertThat(passwordEncoder.matches("ClaveSegura123", usuario.getPasswordHash())).isTrue();

        var resultadoLogin = mockMvc.perform(post("/login").with(csrf())
                        .param("username", "operador")
                        .param("password", "MotoTaller2026*"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/modulos"))
                .andReturn();

        MockHttpSession sesion = (MockHttpSession) resultadoLogin.getRequest().getSession(false);
        assertThat(sesion).isNotNull();

        mockMvc.perform(get("/modulos").session(sesion))
                .andExpect(status().isOk())
                .andExpect(view().name("modulos/index"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("operador")));

        mockMvc.perform(post("/logout").with(csrf()).session(sesion))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?logout"));
    }

    @Test
    void rechazaDuplicadosEnRegistro() throws Exception {
        var dto = new RegistroUsuarioDto();
        dto.setLogin("dup1");
        dto.setNombre("Ana");
        dto.setApellido("Demo");
        dto.setEmail("dup1@mototaller.local");
        dto.setPassword("ClaveSegura123");
        usuarioService.registrar(dto);

        mockMvc.perform(post("/registro").with(csrf())
                        .param("login", "dup1")
                        .param("nombre", "Ana")
                        .param("apellido", "Demo")
                        .param("email", "otro@mototaller.local")
                        .param("password", "ClaveSegura123"))
                .andExpect(status().isOk())
                .andExpect(view().name("registro"))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Ese login ya está registrado.")));
    }
}

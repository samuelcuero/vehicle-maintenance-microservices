package com.samuelcuero.mototaller.portal.config;

import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import com.samuelcuero.mototaller.portal.models.Rol;
import com.samuelcuero.mototaller.portal.models.Usuario;
import com.samuelcuero.mototaller.portal.repository.RolRepository;
import com.samuelcuero.mototaller.portal.repository.UsuarioRepository;

@Component
@ConditionalOnProperty(name = "mototaller.demo.seed-user", havingValue = "true", matchIfMissing = true)
public class DemoUserInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoUserInitializer.class);

    private final RolRepository rolRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final String demoUsername;
    private final String demoPassword;

    public DemoUserInitializer(
            RolRepository rolRepository,
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            @Value("${mototaller.demo.username:operador}") String demoUsername,
            @Value("${mototaller.demo.password:MotoTaller2026*}") String demoPassword) {
        this.rolRepository = rolRepository;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.demoUsername = demoUsername;
        this.demoPassword = demoPassword;
    }

    @Override
    @Transactional
    public void run(String... args) {
        Rol rolUser = rolRepository.findByNombre("ROLE_USER")
                .orElseGet(() -> rolRepository.saveAndFlush(new Rol("ROLE_USER")));

        if (!usuarioRepository.existsByLogin(demoUsername)) {
            Usuario u = new Usuario();
            u.setLogin(demoUsername);
            u.setNombre("Operador");
            u.setApellido("Demo");
            u.setEmail(demoUsername + "@mototaller.local");
            u.setPasswordHash(passwordEncoder.encode(demoPassword));
            u.setEnabled(true);
            u.setRoles(Set.of(rolUser));
            usuarioRepository.saveAndFlush(u);
            log.info("Cuenta demo '{}' inicializada en mototaller_portal.", demoUsername);
        }
    }
}

package com.samuelcuero.mototaller.portal.services;

import java.util.Set;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.samuelcuero.mototaller.portal.dto.RegistroUsuarioDto;
import com.samuelcuero.mototaller.portal.dto.UsuarioRespuestaDto;
import com.samuelcuero.mototaller.portal.mappers.UsuarioMapper;
import com.samuelcuero.mototaller.portal.models.Rol;
import com.samuelcuero.mototaller.portal.models.Usuario;
import com.samuelcuero.mototaller.portal.repository.RolRepository;
import com.samuelcuero.mototaller.portal.repository.UsuarioRepository;

@Service
public class UsuarioService {

    private static final String ROL_BASICO = "ROLE_USER";

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final UsuarioMapper usuarioMapper;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            RolRepository rolRepository,
            UsuarioMapper usuarioMapper,
            PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.usuarioMapper = usuarioMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UsuarioRespuestaDto registrar(RegistroUsuarioDto registro) {
        if (usuarioRepository.existsByLogin(registro.getLogin())) {
            throw new RegistroDuplicadoException("login", "Ese login ya está registrado.");
        }
        if (usuarioRepository.existsByEmail(registro.getEmail())) {
            throw new RegistroDuplicadoException("email", "Ese correo ya está registrado.");
        }

        Rol rolBasico = rolRepository.findByNombre(ROL_BASICO)
                .orElseThrow(() -> new IllegalStateException(
                        "No está configurado el rol básico ROLE_USER en la base de datos."));

        Usuario usuario = usuarioMapper.toEntity(registro);
        usuario.setPasswordHash(passwordEncoder.encode(registro.getPassword()));
        usuario.setEnabled(true);
        usuario.setRoles(Set.of(rolBasico));

        return usuarioMapper.toRespuesta(usuarioRepository.saveAndFlush(usuario));
    }
}

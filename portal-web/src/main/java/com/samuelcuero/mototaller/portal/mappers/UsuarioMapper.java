package com.samuelcuero.mototaller.portal.mappers;

import org.springframework.stereotype.Component;
import com.samuelcuero.mototaller.portal.dto.RegistroUsuarioDto;
import com.samuelcuero.mototaller.portal.dto.UsuarioRespuestaDto;
import com.samuelcuero.mototaller.portal.models.Usuario;

@Component
public class UsuarioMapper {

    public Usuario toEntity(RegistroUsuarioDto registro) {
        Usuario u = new Usuario();
        u.setLogin(registro.getLogin() != null ? registro.getLogin().trim() : null);
        u.setNombre(registro.getNombre() != null ? registro.getNombre().trim() : null);
        u.setApellido(registro.getApellido() != null ? registro.getApellido().trim() : null);
        u.setEmail(registro.getEmail() != null ? registro.getEmail().trim() : null);
        return u;
    }

    public UsuarioRespuestaDto toRespuesta(Usuario usuario) {
        return new UsuarioRespuestaDto(
                usuario.getId(),
                usuario.getLogin(),
                usuario.getNombre(),
                usuario.getApellido(),
                usuario.getEmail(),
                usuario.isEnabled(),
                usuario.getFechaCreacion());
    }
}

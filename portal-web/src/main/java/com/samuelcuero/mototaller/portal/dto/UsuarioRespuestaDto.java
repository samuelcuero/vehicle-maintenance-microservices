package com.samuelcuero.mototaller.portal.dto;

import java.time.LocalDateTime;

public record UsuarioRespuestaDto(
        Long id,
        String login,
        String nombre,
        String apellido,
        String email,
        boolean enabled,
        LocalDateTime fechaCreacion) {
}

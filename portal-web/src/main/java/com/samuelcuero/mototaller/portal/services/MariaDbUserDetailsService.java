package com.samuelcuero.mototaller.portal.services;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.samuelcuero.mototaller.portal.models.Usuario;
import com.samuelcuero.mototaller.portal.repository.UsuarioRepository;

@Service
public class MariaDbUserDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    public MariaDbUserDetailsService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String login) throws UsernameNotFoundException {
        Usuario usuario = usuarioRepository.findByLoginWithRoles(login)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado."));

        var authorities = usuario.getRoles().stream()
                .map(rol -> rol.getNombre())
                .toList();

        return User.withUsername(usuario.getLogin())
                .password(usuario.getPasswordHash())
                .authorities(authorities.toArray(String[]::new))
                .disabled(!usuario.isEnabled())
                .build();
    }
}

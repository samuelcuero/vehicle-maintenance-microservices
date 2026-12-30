package com.samuelcuero.mototaller.portal.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.samuelcuero.mototaller.portal.models.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByLogin(String login);

    boolean existsByLogin(String login);

    boolean existsByEmail(String email);

    @Query("select distinct u from Usuario u left join fetch u.roles where u.login = :login")
    Optional<Usuario> findByLoginWithRoles(@Param("login") String login);
}

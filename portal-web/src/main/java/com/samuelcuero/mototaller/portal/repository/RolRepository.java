package com.samuelcuero.mototaller.portal.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.samuelcuero.mototaller.portal.models.Rol;

public interface RolRepository extends JpaRepository<Rol, Long> {

    Optional<Rol> findByNombre(String nombre);
}

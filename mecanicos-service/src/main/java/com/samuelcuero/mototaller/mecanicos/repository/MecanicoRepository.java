package com.samuelcuero.mototaller.mecanicos.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.samuelcuero.mototaller.mecanicos.models.Mecanico;

@Repository
public interface MecanicoRepository extends JpaRepository<Mecanico, Long> {

    List<Mecanico> findByNumeroDocumentoContainingIgnoreCaseOrNombresContainingIgnoreCaseOrApellidosContainingIgnoreCaseOrEspecialidadContainingIgnoreCase(
            String numeroDocumento, String nombres, String apellidos, String especialidad);

    Optional<Mecanico> findByNumeroDocumentoIgnoreCase(String numeroDocumento);

    boolean existsByNumeroDocumentoIgnoreCase(String numeroDocumento);

    boolean existsByNumeroDocumentoIgnoreCaseAndMecanicoIdNot(String numeroDocumento, Long mecanicoId);
}

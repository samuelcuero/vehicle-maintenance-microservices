package com.samuelcuero.mototaller.clientes.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.samuelcuero.mototaller.clientes.models.Cliente;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    List<Cliente> findByNumeroDocumentoContainingIgnoreCaseOrNombresContainingIgnoreCase(
            String numeroDocumento, String nombres);

    Optional<Cliente> findByNumeroDocumentoIgnoreCase(String numeroDocumento);

    boolean existsByNumeroDocumentoIgnoreCase(String numeroDocumento);

    boolean existsByNumeroDocumentoIgnoreCaseAndClienteIdNot(String numeroDocumento, Long clienteId);
}

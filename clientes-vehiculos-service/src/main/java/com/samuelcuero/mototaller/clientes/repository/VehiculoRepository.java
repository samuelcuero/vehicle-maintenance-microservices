package com.samuelcuero.mototaller.clientes.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.samuelcuero.mototaller.clientes.models.Vehiculo;

@Repository
public interface VehiculoRepository extends JpaRepository<Vehiculo, Long> {

    @Query("SELECT v FROM Vehiculo v JOIN FETCH v.cliente ORDER BY v.vehiculoId DESC")
    List<Vehiculo> listarConCliente();

    @Query("SELECT v FROM Vehiculo v JOIN FETCH v.cliente c WHERE c.clienteId = :clienteId ORDER BY v.vehiculoId DESC")
    List<Vehiculo> listarPorCliente(@Param("clienteId") Long clienteId);

    @Query("SELECT v FROM Vehiculo v JOIN FETCH v.cliente c "
            + "WHERE LOWER(v.placa) LIKE LOWER(CONCAT('%', :filtro, '%')) "
            + "OR LOWER(v.marca) LIKE LOWER(CONCAT('%', :filtro, '%')) "
            + "OR LOWER(c.nombres) LIKE LOWER(CONCAT('%', :filtro, '%')) "
            + "OR LOWER(c.numeroDocumento) LIKE LOWER(CONCAT('%', :filtro, '%')) "
            + "ORDER BY v.vehiculoId DESC")
    List<Vehiculo> buscarConCliente(@Param("filtro") String filtro);

    @Query("SELECT v FROM Vehiculo v JOIN FETCH v.cliente WHERE v.vehiculoId = :id")
    Optional<Vehiculo> buscarPorIdConCliente(@Param("id") Long id);

    @Query("SELECT v FROM Vehiculo v JOIN FETCH v.cliente WHERE LOWER(v.placa) = LOWER(:placa)")
    Optional<Vehiculo> buscarPorPlacaConCliente(@Param("placa") String placa);

    boolean existsByPlacaIgnoreCase(String placa);

    boolean existsByPlacaIgnoreCaseAndVehiculoIdNot(String placa, Long vehiculoId);

    boolean existsByCliente_ClienteId(Long clienteId);
}

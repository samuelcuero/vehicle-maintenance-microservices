package com.samuelcuero.mototaller.facturacion.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.samuelcuero.mototaller.facturacion.models.Factura;

@Repository
public interface FacturaRepository extends JpaRepository<Factura, Long> {

    @Query("SELECT f FROM Factura f ORDER BY f.facturaId DESC")
    List<Factura> listarResumen();

    @Query("SELECT f FROM Factura f "
            + "WHERE LOWER(f.numeroFactura) LIKE LOWER(CONCAT('%', :filtro, '%')) "
            + "OR LOWER(f.clienteNombre) LIKE LOWER(CONCAT('%', :filtro, '%')) "
            + "OR LOWER(f.clienteDocumento) LIKE LOWER(CONCAT('%', :filtro, '%')) "
            + "OR LOWER(f.vehiculoPlaca) LIKE LOWER(CONCAT('%', :filtro, '%')) "
            + "ORDER BY f.facturaId DESC")
    List<Factura> buscarResumen(@Param("filtro") String filtro);

    @Query("SELECT DISTINCT f FROM Factura f LEFT JOIN FETCH f.detalles WHERE f.facturaId = :id")
    Optional<Factura> buscarPorIdConDetalles(@Param("id") Long id);

    @Query("SELECT DISTINCT f FROM Factura f LEFT JOIN FETCH f.detalles WHERE LOWER(f.numeroFactura) = LOWER(:numero)")
    Optional<Factura> buscarPorNumeroConDetalles(@Param("numero") String numeroFactura);

    boolean existsByNumeroFacturaIgnoreCase(String numeroFactura);

    boolean existsByNumeroFacturaIgnoreCaseAndFacturaIdNot(String numeroFactura, Long facturaId);

    long countByClienteId(Long clienteId);

    long countByVehiculoId(Long vehiculoId);

    long countByMecanicoId(Long mecanicoId);
}

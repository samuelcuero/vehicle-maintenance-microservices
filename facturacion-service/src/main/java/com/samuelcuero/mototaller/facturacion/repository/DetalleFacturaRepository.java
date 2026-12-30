package com.samuelcuero.mototaller.facturacion.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.samuelcuero.mototaller.facturacion.models.DetalleFactura;

@Repository
public interface DetalleFacturaRepository extends JpaRepository<DetalleFactura, Long> {

    long countByProductoId(Long productoId);

    long countByTipoServicioId(Long tipoServicioId);
}

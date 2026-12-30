package com.samuelcuero.mototaller.clientes.clients;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import com.samuelcuero.mototaller.clientes.dto.ReferenciaFacturaDTO;
import com.samuelcuero.mototaller.clientes.exceptions.ServicioDependienteException;

@Component
public class FacturacionReferenciaClient {

    private final RestClient facturacionRestClient;

    public FacturacionReferenciaClient(@Qualifier("facturacionRestClient") RestClient facturacionRestClient) {
        this.facturacionRestClient = facturacionRestClient;
    }

    public boolean clienteTieneFacturas(Long clienteId) {
        try {
            ReferenciaFacturaDTO respuesta = facturacionRestClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/v1/facturas/referencias")
                            .queryParam("clienteId", clienteId)
                            .build())
                    .retrieve()
                    .body(ReferenciaFacturaDTO.class);
            return respuesta != null && respuesta.isReferenciado();
        } catch (RestClientException ex) {
            throw new ServicioDependienteException(
                    "No se pudo verificar en facturacion-service si el cliente posee facturas asociadas. "
                            + "Por seguridad de integridad no se ejecutó el borrado.",
                    ex);
        }
    }

    public boolean vehiculoTieneFacturas(Long vehiculoId) {
        try {
            ReferenciaFacturaDTO respuesta = facturacionRestClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/v1/facturas/referencias")
                            .queryParam("vehiculoId", vehiculoId)
                            .build())
                    .retrieve()
                    .body(ReferenciaFacturaDTO.class);
            return respuesta != null && respuesta.isReferenciado();
        } catch (RestClientException ex) {
            throw new ServicioDependienteException(
                    "No se pudo verificar en facturacion-service si el vehículo posee facturas asociadas. "
                            + "Por seguridad de integridad no se ejecutó el borrado.",
                    ex);
        }
    }
}

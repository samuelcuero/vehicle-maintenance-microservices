package com.samuelcuero.mototaller.mecanicos.clients;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import com.samuelcuero.mototaller.mecanicos.dto.ReferenciaFacturaDTO;
import com.samuelcuero.mototaller.mecanicos.exceptions.ServicioDependienteException;

@Component
public class FacturacionReferenciaClient {

    private final RestClient facturacionRestClient;

    public FacturacionReferenciaClient(@Qualifier("facturacionRestClient") RestClient facturacionRestClient) {
        this.facturacionRestClient = facturacionRestClient;
    }

    public boolean mecanicoTieneFacturas(Long mecanicoId) {
        try {
            ReferenciaFacturaDTO respuesta = facturacionRestClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/v1/facturas/referencias")
                            .queryParam("mecanicoId", mecanicoId)
                            .build())
                    .retrieve()
                    .body(ReferenciaFacturaDTO.class);
            return respuesta != null && respuesta.isReferenciado();
        } catch (RestClientException ex) {
            throw new ServicioDependienteException(
                    "No se pudo verificar en facturacion-service si el mecánico posee facturas asociadas. "
                            + "Por seguridad de integridad no se ejecutó el borrado.",
                    ex);
        }
    }
}

package com.samuelcuero.mototaller.catalogo.clients;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import com.samuelcuero.mototaller.catalogo.dto.ReferenciaFacturaDTO;
import com.samuelcuero.mototaller.catalogo.exceptions.ServicioDependienteException;

@Component
public class FacturacionReferenciaClient {

    private final RestClient facturacionRestClient;

    public FacturacionReferenciaClient(@Qualifier("facturacionRestClient") RestClient facturacionRestClient) {
        this.facturacionRestClient = facturacionRestClient;
    }

    public boolean productoTieneFacturas(Long productoId) {
        try {
            ReferenciaFacturaDTO respuesta = facturacionRestClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/v1/facturas/referencias")
                            .queryParam("productoId", productoId)
                            .build())
                    .retrieve()
                    .body(ReferenciaFacturaDTO.class);
            return respuesta != null && respuesta.isReferenciado();
        } catch (RestClientException ex) {
            throw new ServicioDependienteException(
                    "No se pudo verificar en facturacion-service si el producto está referenciado en facturas.",
                    ex);
        }
    }

    public boolean tipoServicioTieneFacturas(Long tipoServicioId) {
        try {
            ReferenciaFacturaDTO respuesta = facturacionRestClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/v1/facturas/referencias")
                            .queryParam("tipoServicioId", tipoServicioId)
                            .build())
                    .retrieve()
                    .body(ReferenciaFacturaDTO.class);
            return respuesta != null && respuesta.isReferenciado();
        } catch (RestClientException ex) {
            throw new ServicioDependienteException(
                    "No se pudo verificar en facturacion-service si el tipo de servicio está usado en facturas.",
                    ex);
        }
    }
}

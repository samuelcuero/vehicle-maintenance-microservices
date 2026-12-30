package com.samuelcuero.mototaller.portal.clients;

import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import com.samuelcuero.mototaller.portal.dto.FacturaDTO;
import com.samuelcuero.mototaller.portal.services.FacturaService;

@Service
public class FacturaRestServiceImpl implements FacturaService {

    private static final String SERVICIO = "facturacion-service (:8084)";
    private static final Logger log = LoggerFactory.getLogger(FacturaRestServiceImpl.class);
    private static final ParameterizedTypeReference<List<FacturaDTO>> LISTA_TYPE =
            new ParameterizedTypeReference<>() {};

    private final RestClient restClient;
    private final ApiErrorTranslator errorTranslator;

    public FacturaRestServiceImpl(
            @Qualifier("facturacionRestClient") RestClient restClient,
            ApiErrorTranslator errorTranslator) {
        this.restClient = restClient;
        this.errorTranslator = errorTranslator;
    }

    @Override
    public List<FacturaDTO> listar() {
        try {
            List<FacturaDTO> res = restClient.get()
                    .uri("/api/v1/facturas")
                    .retrieve()
                    .body(LISTA_TYPE);
            return res != null ? res : List.of();
        } catch (RestClientException ex) {
            throw errorTranslator.traducir(SERVICIO, ex);
        }
    }

    @Override
    public List<FacturaDTO> buscar(String filtro) {
        try {
            List<FacturaDTO> res = restClient.get()
                    .uri(u -> u.path("/api/v1/facturas").queryParam("filtro", filtro).build())
                    .retrieve()
                    .body(LISTA_TYPE);
            return res != null ? res : List.of();
        } catch (RestClientException ex) {
            throw errorTranslator.traducir(SERVICIO, ex);
        }
    }

    @Override
    public FacturaDTO buscarPorId(Long id) {
        try {
            return restClient.get()
                    .uri("/api/v1/facturas/{id}", id)
                    .retrieve()
                    .body(FacturaDTO.class);
        } catch (RestClientException ex) {
            throw errorTranslator.traducir(SERVICIO, ex);
        }
    }

    @Override
    public FacturaDTO guardar(FacturaDTO dto) {
        try {
            return restClient.post()
                    .uri("/api/v1/facturas")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(dto)
                    .retrieve()
                    .body(FacturaDTO.class);
        } catch (ResourceAccessException timeoutEx) {
            // Evitar reintentar una escritura sin comprobar primero si ya se ejecutó en facturacion-service
            Optional<FacturaDTO> yaPersistida = verificarPorNumeroSilencioso(dto.getNumeroFactura());
            if (yaPersistida.isPresent()) {
                log.info("Factura {} confirmada en facturacion-service tras verificación post-timeout.",
                        dto.getNumeroFactura());
                return yaPersistida.get();
            }
            throw errorTranslator.traducir(SERVICIO, timeoutEx);
        } catch (RestClientException ex) {
            throw errorTranslator.traducir(SERVICIO, ex);
        }
    }

    @Override
    public FacturaDTO actualizar(Long id, FacturaDTO dto) {
        try {
            return restClient.put()
                    .uri("/api/v1/facturas/{id}", id)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(dto)
                    .retrieve()
                    .body(FacturaDTO.class);
        } catch (RestClientException ex) {
            throw errorTranslator.traducir(SERVICIO, ex);
        }
    }

    @Override
    public FacturaDTO reintentarSincronizacion(Long id) {
        try {
            return restClient.post()
                    .uri("/api/v1/facturas/{id}/reintentar-sincronizacion", id)
                    .retrieve()
                    .body(FacturaDTO.class);
        } catch (RestClientException ex) {
            throw errorTranslator.traducir(SERVICIO, ex);
        }
    }

    @Override
    public void eliminar(Long id) {
        try {
            restClient.delete()
                    .uri("/api/v1/facturas/{id}", id)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException ex) {
            throw errorTranslator.traducir(SERVICIO, ex);
        }
    }

    private Optional<FacturaDTO> verificarPorNumeroSilencioso(String numeroFactura) {
        if (numeroFactura == null || numeroFactura.isBlank()) {
            return Optional.empty();
        }
        try {
            FacturaDTO encontrada = restClient.get()
                    .uri("/api/v1/facturas/numero/{numero}", numeroFactura.trim())
                    .retrieve()
                    .body(FacturaDTO.class);
            return Optional.ofNullable(encontrada);
        } catch (Exception ignored) {
            return Optional.empty();
        }
    }
}

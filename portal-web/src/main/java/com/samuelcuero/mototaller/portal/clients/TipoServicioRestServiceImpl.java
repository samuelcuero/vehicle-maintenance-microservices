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
import com.samuelcuero.mototaller.portal.dto.TipoServicioDTO;
import com.samuelcuero.mototaller.portal.services.TipoServicioService;

@Service
public class TipoServicioRestServiceImpl implements TipoServicioService {

    private static final String SERVICIO = "catalogo-service (:8083)";
    private static final Logger log = LoggerFactory.getLogger(TipoServicioRestServiceImpl.class);
    private static final ParameterizedTypeReference<List<TipoServicioDTO>> LISTA_TYPE =
            new ParameterizedTypeReference<>() {};

    private final RestClient restClient;
    private final ApiErrorTranslator errorTranslator;

    public TipoServicioRestServiceImpl(
            @Qualifier("catalogoRestClient") RestClient restClient,
            ApiErrorTranslator errorTranslator) {
        this.restClient = restClient;
        this.errorTranslator = errorTranslator;
    }

    @Override
    public List<TipoServicioDTO> listar() {
        try {
            List<TipoServicioDTO> res = restClient.get()
                    .uri("/api/v1/tipo-servicios")
                    .retrieve()
                    .body(LISTA_TYPE);
            return res != null ? res : List.of();
        } catch (RestClientException ex) {
            throw errorTranslator.traducir(SERVICIO, ex);
        }
    }

    @Override
    public List<TipoServicioDTO> buscar(String filtro) {
        try {
            List<TipoServicioDTO> res = restClient.get()
                    .uri(u -> u.path("/api/v1/tipo-servicios").queryParam("filtro", filtro).build())
                    .retrieve()
                    .body(LISTA_TYPE);
            return res != null ? res : List.of();
        } catch (RestClientException ex) {
            throw errorTranslator.traducir(SERVICIO, ex);
        }
    }

    @Override
    public TipoServicioDTO buscarPorId(Long id) {
        try {
            return restClient.get()
                    .uri("/api/v1/tipo-servicios/{id}", id)
                    .retrieve()
                    .body(TipoServicioDTO.class);
        } catch (RestClientException ex) {
            throw errorTranslator.traducir(SERVICIO, ex);
        }
    }

    @Override
    public TipoServicioDTO guardar(TipoServicioDTO dto) {
        try {
            return restClient.post()
                    .uri("/api/v1/tipo-servicios")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(dto)
                    .retrieve()
                    .body(TipoServicioDTO.class);
        } catch (ResourceAccessException timeoutEx) {
            Optional<TipoServicioDTO> yaPersistido = verificarPorNombreSilencioso(dto.getNombre());
            if (yaPersistido.isPresent()) {
                log.info("Escritura de tipo de servicio '{}' confirmada tras verificación post-timeout.",
                        dto.getNombre());
                return yaPersistido.get();
            }
            throw errorTranslator.traducir(SERVICIO, timeoutEx);
        } catch (RestClientException ex) {
            throw errorTranslator.traducir(SERVICIO, ex);
        }
    }

    @Override
    public TipoServicioDTO actualizar(Long id, TipoServicioDTO dto) {
        try {
            return restClient.put()
                    .uri("/api/v1/tipo-servicios/{id}", id)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(dto)
                    .retrieve()
                    .body(TipoServicioDTO.class);
        } catch (RestClientException ex) {
            throw errorTranslator.traducir(SERVICIO, ex);
        }
    }

    @Override
    public void eliminar(Long id) {
        try {
            restClient.delete()
                    .uri("/api/v1/tipo-servicios/{id}", id)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException ex) {
            throw errorTranslator.traducir(SERVICIO, ex);
        }
    }

    private Optional<TipoServicioDTO> verificarPorNombreSilencioso(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            return Optional.empty();
        }
        try {
            TipoServicioDTO encontrado = restClient.get()
                    .uri("/api/v1/tipo-servicios/nombre/{nombre}", nombre.trim())
                    .retrieve()
                    .body(TipoServicioDTO.class);
            return Optional.ofNullable(encontrado);
        } catch (Exception ignored) {
            return Optional.empty();
        }
    }
}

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
import com.samuelcuero.mototaller.portal.dto.ClienteDTO;
import com.samuelcuero.mototaller.portal.services.ClienteService;

@Service
public class ClienteRestServiceImpl implements ClienteService {

    private static final String SERVICIO = "clientes-vehiculos-service (:8081)";
    private static final Logger log = LoggerFactory.getLogger(ClienteRestServiceImpl.class);
    private static final ParameterizedTypeReference<List<ClienteDTO>> LISTA_TYPE =
            new ParameterizedTypeReference<>() {};

    private final RestClient restClient;
    private final ApiErrorTranslator errorTranslator;

    public ClienteRestServiceImpl(
            @Qualifier("clientesVehiculosRestClient") RestClient restClient,
            ApiErrorTranslator errorTranslator) {
        this.restClient = restClient;
        this.errorTranslator = errorTranslator;
    }

    @Override
    public List<ClienteDTO> listar() {
        try {
            List<ClienteDTO> res = restClient.get()
                    .uri("/api/v1/clientes")
                    .retrieve()
                    .body(LISTA_TYPE);
            return res != null ? res : List.of();
        } catch (RestClientException ex) {
            throw errorTranslator.traducir(SERVICIO, ex);
        }
    }

    @Override
    public List<ClienteDTO> buscar(String filtro) {
        try {
            List<ClienteDTO> res = restClient.get()
                    .uri(u -> u.path("/api/v1/clientes").queryParam("filtro", filtro).build())
                    .retrieve()
                    .body(LISTA_TYPE);
            return res != null ? res : List.of();
        } catch (RestClientException ex) {
            throw errorTranslator.traducir(SERVICIO, ex);
        }
    }

    @Override
    public ClienteDTO buscarPorId(Long id) {
        try {
            return restClient.get()
                    .uri("/api/v1/clientes/{id}", id)
                    .retrieve()
                    .body(ClienteDTO.class);
        } catch (RestClientException ex) {
            throw errorTranslator.traducir(SERVICIO, ex);
        }
    }

    @Override
    public ClienteDTO guardar(ClienteDTO dto) {
        try {
            return restClient.post()
                    .uri("/api/v1/clientes")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(dto)
                    .retrieve()
                    .body(ClienteDTO.class);
        } catch (ResourceAccessException timeoutEx) {
            // Comprobar si la escritura ya se ejecutó antes de fallar o permitir un reintento duplicado
            Optional<ClienteDTO> yaPersistido = verificarPorDocumentoSilencioso(dto.getNumeroDocumento());
            if (yaPersistido.isPresent()) {
                log.info("Escritura de cliente {} confirmada tras verificación post-timeout.",
                        dto.getNumeroDocumento());
                return yaPersistido.get();
            }
            throw errorTranslator.traducir(SERVICIO, timeoutEx);
        } catch (RestClientException ex) {
            throw errorTranslator.traducir(SERVICIO, ex);
        }
    }

    @Override
    public ClienteDTO actualizar(Long id, ClienteDTO dto) {
        try {
            return restClient.put()
                    .uri("/api/v1/clientes/{id}", id)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(dto)
                    .retrieve()
                    .body(ClienteDTO.class);
        } catch (RestClientException ex) {
            throw errorTranslator.traducir(SERVICIO, ex);
        }
    }

    @Override
    public void eliminar(Long id) {
        try {
            restClient.delete()
                    .uri("/api/v1/clientes/{id}", id)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException ex) {
            throw errorTranslator.traducir(SERVICIO, ex);
        }
    }

    private Optional<ClienteDTO> verificarPorDocumentoSilencioso(String documento) {
        if (documento == null || documento.isBlank()) {
            return Optional.empty();
        }
        try {
            ClienteDTO encontrado = restClient.get()
                    .uri("/api/v1/clientes/documento/{doc}", documento.trim())
                    .retrieve()
                    .body(ClienteDTO.class);
            return Optional.ofNullable(encontrado);
        } catch (Exception ignored) {
            return Optional.empty();
        }
    }
}

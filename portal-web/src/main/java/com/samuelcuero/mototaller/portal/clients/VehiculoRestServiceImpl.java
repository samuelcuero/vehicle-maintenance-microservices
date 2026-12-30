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
import com.samuelcuero.mototaller.portal.dto.VehiculoDTO;
import com.samuelcuero.mototaller.portal.services.VehiculoService;

@Service
public class VehiculoRestServiceImpl implements VehiculoService {

    private static final String SERVICIO = "clientes-vehiculos-service (:8081)";
    private static final Logger log = LoggerFactory.getLogger(VehiculoRestServiceImpl.class);
    private static final ParameterizedTypeReference<List<VehiculoDTO>> LISTA_TYPE =
            new ParameterizedTypeReference<>() {};

    private final RestClient restClient;
    private final ApiErrorTranslator errorTranslator;

    public VehiculoRestServiceImpl(
            @Qualifier("clientesVehiculosRestClient") RestClient restClient,
            ApiErrorTranslator errorTranslator) {
        this.restClient = restClient;
        this.errorTranslator = errorTranslator;
    }

    @Override
    public List<VehiculoDTO> listar() {
        try {
            List<VehiculoDTO> res = restClient.get()
                    .uri("/api/v1/vehiculos")
                    .retrieve()
                    .body(LISTA_TYPE);
            return res != null ? res : List.of();
        } catch (RestClientException ex) {
            throw errorTranslator.traducir(SERVICIO, ex);
        }
    }

    @Override
    public List<VehiculoDTO> buscar(String filtro) {
        try {
            List<VehiculoDTO> res = restClient.get()
                    .uri(u -> u.path("/api/v1/vehiculos").queryParam("filtro", filtro).build())
                    .retrieve()
                    .body(LISTA_TYPE);
            return res != null ? res : List.of();
        } catch (RestClientException ex) {
            throw errorTranslator.traducir(SERVICIO, ex);
        }
    }

    @Override
    public VehiculoDTO buscarPorId(Long id) {
        try {
            return restClient.get()
                    .uri("/api/v1/vehiculos/{id}", id)
                    .retrieve()
                    .body(VehiculoDTO.class);
        } catch (RestClientException ex) {
            throw errorTranslator.traducir(SERVICIO, ex);
        }
    }

    @Override
    public VehiculoDTO guardar(VehiculoDTO dto) {
        try {
            return restClient.post()
                    .uri("/api/v1/vehiculos")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(dto)
                    .retrieve()
                    .body(VehiculoDTO.class);
        } catch (ResourceAccessException timeoutEx) {
            Optional<VehiculoDTO> yaPersistido = verificarPorPlacaSilencioso(dto.getPlaca());
            if (yaPersistido.isPresent()) {
                log.info("Escritura de vehículo {} confirmada tras verificación post-timeout.", dto.getPlaca());
                return yaPersistido.get();
            }
            throw errorTranslator.traducir(SERVICIO, timeoutEx);
        } catch (RestClientException ex) {
            throw errorTranslator.traducir(SERVICIO, ex);
        }
    }

    @Override
    public VehiculoDTO actualizar(Long id, VehiculoDTO dto) {
        try {
            return restClient.put()
                    .uri("/api/v1/vehiculos/{id}", id)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(dto)
                    .retrieve()
                    .body(VehiculoDTO.class);
        } catch (RestClientException ex) {
            throw errorTranslator.traducir(SERVICIO, ex);
        }
    }

    @Override
    public void eliminar(Long id) {
        try {
            restClient.delete()
                    .uri("/api/v1/vehiculos/{id}", id)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException ex) {
            throw errorTranslator.traducir(SERVICIO, ex);
        }
    }

    private Optional<VehiculoDTO> verificarPorPlacaSilencioso(String placa) {
        if (placa == null || placa.isBlank()) {
            return Optional.empty();
        }
        try {
            VehiculoDTO encontrado = restClient.get()
                    .uri("/api/v1/vehiculos/placa/{placa}", placa.trim().toUpperCase())
                    .retrieve()
                    .body(VehiculoDTO.class);
            return Optional.ofNullable(encontrado);
        } catch (Exception ignored) {
            return Optional.empty();
        }
    }
}

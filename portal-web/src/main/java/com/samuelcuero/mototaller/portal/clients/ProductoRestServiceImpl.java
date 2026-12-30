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
import com.samuelcuero.mototaller.portal.dto.ProductoDTO;
import com.samuelcuero.mototaller.portal.services.ProductoService;

@Service
public class ProductoRestServiceImpl implements ProductoService {

    private static final String SERVICIO = "catalogo-service (:8083)";
    private static final Logger log = LoggerFactory.getLogger(ProductoRestServiceImpl.class);
    private static final ParameterizedTypeReference<List<ProductoDTO>> LISTA_TYPE =
            new ParameterizedTypeReference<>() {};

    private final RestClient restClient;
    private final ApiErrorTranslator errorTranslator;

    public ProductoRestServiceImpl(
            @Qualifier("catalogoRestClient") RestClient restClient,
            ApiErrorTranslator errorTranslator) {
        this.restClient = restClient;
        this.errorTranslator = errorTranslator;
    }

    @Override
    public List<ProductoDTO> listar() {
        try {
            List<ProductoDTO> res = restClient.get()
                    .uri("/api/v1/productos")
                    .retrieve()
                    .body(LISTA_TYPE);
            return res != null ? res : List.of();
        } catch (RestClientException ex) {
            throw errorTranslator.traducir(SERVICIO, ex);
        }
    }

    @Override
    public List<ProductoDTO> buscar(String filtro) {
        try {
            List<ProductoDTO> res = restClient.get()
                    .uri(u -> u.path("/api/v1/productos").queryParam("filtro", filtro).build())
                    .retrieve()
                    .body(LISTA_TYPE);
            return res != null ? res : List.of();
        } catch (RestClientException ex) {
            throw errorTranslator.traducir(SERVICIO, ex);
        }
    }

    @Override
    public ProductoDTO buscarPorId(Long id) {
        try {
            return restClient.get()
                    .uri("/api/v1/productos/{id}", id)
                    .retrieve()
                    .body(ProductoDTO.class);
        } catch (RestClientException ex) {
            throw errorTranslator.traducir(SERVICIO, ex);
        }
    }

    @Override
    public ProductoDTO guardar(ProductoDTO dto) {
        try {
            return restClient.post()
                    .uri("/api/v1/productos")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(dto)
                    .retrieve()
                    .body(ProductoDTO.class);
        } catch (ResourceAccessException timeoutEx) {
            Optional<ProductoDTO> yaPersistido = verificarPorCodigoSilencioso(dto.getCodigo());
            if (yaPersistido.isPresent()) {
                log.info("Escritura de producto {} confirmada tras verificación post-timeout.", dto.getCodigo());
                return yaPersistido.get();
            }
            throw errorTranslator.traducir(SERVICIO, timeoutEx);
        } catch (RestClientException ex) {
            throw errorTranslator.traducir(SERVICIO, ex);
        }
    }

    @Override
    public ProductoDTO actualizar(Long id, ProductoDTO dto) {
        try {
            return restClient.put()
                    .uri("/api/v1/productos/{id}", id)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(dto)
                    .retrieve()
                    .body(ProductoDTO.class);
        } catch (RestClientException ex) {
            throw errorTranslator.traducir(SERVICIO, ex);
        }
    }

    @Override
    public void eliminar(Long id) {
        try {
            restClient.delete()
                    .uri("/api/v1/productos/{id}", id)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException ex) {
            throw errorTranslator.traducir(SERVICIO, ex);
        }
    }

    private Optional<ProductoDTO> verificarPorCodigoSilencioso(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            return Optional.empty();
        }
        try {
            ProductoDTO encontrado = restClient.get()
                    .uri("/api/v1/productos/codigo/{codigo}", codigo.trim())
                    .retrieve()
                    .body(ProductoDTO.class);
            return Optional.ofNullable(encontrado);
        } catch (Exception ignored) {
            return Optional.empty();
        }
    }
}

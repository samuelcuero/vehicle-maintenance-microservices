package com.samuelcuero.mototaller.facturacion.clients;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import com.samuelcuero.mototaller.facturacion.dto.CatalogosRemotosDTO.MecanicoRemotoDTO;
import com.samuelcuero.mototaller.facturacion.exceptions.ReglaNegocioException;
import com.samuelcuero.mototaller.facturacion.exceptions.ServicioDependienteException;

@Component
public class MecanicosClient {

    private final RestClient restClient;

    public MecanicosClient(@Qualifier("mecanicosRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    public MecanicoRemotoDTO obtenerMecanico(Long mecanicoId) {
        try {
            MecanicoRemotoDTO dto = restClient.get()
                    .uri("/api/v1/mecanicos/{id}", mecanicoId)
                    .retrieve()
                    .body(MecanicoRemotoDTO.class);
            if (dto == null) {
                throw new ReglaNegocioException("mecanicoId", "El mecánico seleccionado no existe.");
            }
            return dto;
        } catch (HttpClientErrorException.NotFound ex) {
            throw new ReglaNegocioException("mecanicoId", "El mecánico seleccionado no existe.");
        } catch (RestClientException ex) {
            throw new ServicioDependienteException(
                    "No fue posible comunicarse con mecanicos-service (:8082) para validar el mecánico.",
                    ex);
        }
    }
}

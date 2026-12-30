package com.samuelcuero.mototaller.facturacion.clients;

import java.util.Map;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import com.samuelcuero.mototaller.facturacion.dto.ApiErrorResponse;
import com.samuelcuero.mototaller.facturacion.dto.CatalogosRemotosDTO.ClienteRemotoDTO;
import com.samuelcuero.mototaller.facturacion.dto.CatalogosRemotosDTO.VehiculoRemotoDTO;
import com.samuelcuero.mototaller.facturacion.exceptions.ReglaNegocioException;
import com.samuelcuero.mototaller.facturacion.exceptions.ServicioDependienteException;

@Component
public class ClientesVehiculosClient {

    private final RestClient restClient;

    public ClientesVehiculosClient(
            @Qualifier("clientesVehiculosRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    public ClienteRemotoDTO obtenerCliente(Long clienteId) {
        try {
            ClienteRemotoDTO dto = restClient.get()
                    .uri("/api/v1/clientes/{id}", clienteId)
                    .retrieve()
                    .body(ClienteRemotoDTO.class);
            if (dto == null) {
                throw new ReglaNegocioException("clienteId", "El cliente seleccionado no existe.");
            }
            return dto;
        } catch (HttpClientErrorException.NotFound ex) {
            throw new ReglaNegocioException("clienteId", "El cliente seleccionado no existe.");
        } catch (RestClientException ex) {
            throw new ServicioDependienteException(
                    "No fue posible comunicarse con clientes-vehiculos-service (:8081) para validar el cliente.",
                    ex);
        }
    }

    public VehiculoRemotoDTO obtenerVehiculo(Long vehiculoId) {
        try {
            VehiculoRemotoDTO dto = restClient.get()
                    .uri("/api/v1/vehiculos/{id}", vehiculoId)
                    .retrieve()
                    .body(VehiculoRemotoDTO.class);
            if (dto == null) {
                throw new ReglaNegocioException("vehiculoId", "El vehículo seleccionado no existe.");
            }
            return dto;
        } catch (HttpClientErrorException.NotFound ex) {
            throw new ReglaNegocioException("vehiculoId", "El vehículo seleccionado no existe.");
        } catch (RestClientException ex) {
            throw new ServicioDependienteException(
                    "No fue posible comunicarse con clientes-vehiculos-service (:8081) para validar el vehículo.",
                    ex);
        }
    }

    public VehiculoRemotoDTO actualizarKilometrajeVehiculo(Long vehiculoId, Integer nuevoKilometraje) {
        try {
            return restClient.patch()
                    .uri("/api/v1/vehiculos/{id}/kilometraje", vehiculoId)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of("kilometrajeActual", nuevoKilometraje))
                    .retrieve()
                    .body(VehiculoRemotoDTO.class);
        } catch (HttpClientErrorException.BadRequest ex) {
            ApiErrorResponse err = ex.getResponseBodyAs(ApiErrorResponse.class);
            String msg = (err != null && err.getMensaje() != null)
                    ? err.getMensaje()
                    : "El kilometraje indicado fue rechazado por clientes-vehiculos-service.";
            throw new ReglaNegocioException("kilometrajeAtencion", msg);
        } catch (RestClientException ex) {
            throw new ServicioDependienteException(
                    "No se pudo actualizar el kilometraje en clientes-vehiculos-service (:8081): "
                            + ex.getMessage(),
                    ex);
        }
    }
}

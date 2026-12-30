package com.samuelcuero.mototaller.facturacion.clients;

import java.util.List;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import com.samuelcuero.mototaller.facturacion.dto.ApiErrorResponse;
import com.samuelcuero.mototaller.facturacion.dto.CatalogosRemotosDTO.AjusteStockItemDTO;
import com.samuelcuero.mototaller.facturacion.dto.CatalogosRemotosDTO.ProductoRemotoDTO;
import com.samuelcuero.mototaller.facturacion.dto.CatalogosRemotosDTO.TipoServicioRemotoDTO;
import com.samuelcuero.mototaller.facturacion.exceptions.ReglaNegocioException;
import com.samuelcuero.mototaller.facturacion.exceptions.ServicioDependienteException;

@Component
public class CatalogoClient {

    private final RestClient restClient;

    public CatalogoClient(@Qualifier("catalogoRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    public ProductoRemotoDTO obtenerProducto(Long productoId, int numeroFila) {
        try {
            ProductoRemotoDTO dto = restClient.get()
                    .uri("/api/v1/productos/{id}", productoId)
                    .retrieve()
                    .body(ProductoRemotoDTO.class);
            if (dto == null) {
                throw new ReglaNegocioException(
                        "El producto seleccionado en el ítem #" + numeroFila + " no existe.");
            }
            return dto;
        } catch (HttpClientErrorException.NotFound ex) {
            throw new ReglaNegocioException(
                    "El producto seleccionado en el ítem #" + numeroFila + " no existe.");
        } catch (RestClientException ex) {
            throw new ServicioDependienteException(
                    "No fue posible comunicarse con catalogo-service (:8083) para validar productos.",
                    ex);
        }
    }

    public TipoServicioRemotoDTO obtenerTipoServicio(Long tipoServicioId, int numeroFila) {
        try {
            TipoServicioRemotoDTO dto = restClient.get()
                    .uri("/api/v1/tipo-servicios/{id}", tipoServicioId)
                    .retrieve()
                    .body(TipoServicioRemotoDTO.class);
            if (dto == null) {
                throw new ReglaNegocioException(
                        "El tipo de servicio seleccionado en el ítem #" + numeroFila + " no existe.");
            }
            return dto;
        } catch (HttpClientErrorException.NotFound ex) {
            throw new ReglaNegocioException(
                    "El tipo de servicio seleccionado en el ítem #" + numeroFila + " no existe.");
        } catch (RestClientException ex) {
            throw new ServicioDependienteException(
                    "No fue posible comunicarse con catalogo-service (:8083) para validar tipos de servicio.",
                    ex);
        }
    }

    public void ajustarStockLote(List<AjusteStockItemDTO> ajustes) {
        if (ajustes == null || ajustes.isEmpty()) {
            return;
        }
        try {
            restClient.post()
                    .uri("/api/v1/productos/ajustar-stock")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(ajustes)
                    .retrieve()
                    .toBodilessEntity();
        } catch (HttpClientErrorException.BadRequest | HttpClientErrorException.NotFound ex) {
            ApiErrorResponse err = ex.getResponseBodyAs(ApiErrorResponse.class);
            String msg = (err != null && err.getMensaje() != null)
                    ? err.getMensaje()
                    : "El ajuste de inventario fue rechazado por catalogo-service.";
            throw new ReglaNegocioException("detalles", msg);
        } catch (RestClientException ex) {
            throw new ServicioDependienteException(
                    "No fue posible sincronizar el inventario en catalogo-service (:8083): "
                            + ex.getMessage(),
                    ex);
        }
    }
}

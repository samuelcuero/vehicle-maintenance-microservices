package com.samuelcuero.mototaller.portal.clients;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import com.samuelcuero.mototaller.portal.dto.ApiErrorResponse;
import com.samuelcuero.mototaller.portal.services.ComunicacionMicroservicioException;
import com.samuelcuero.mototaller.portal.services.RecursoNoEncontradoException;
import com.samuelcuero.mototaller.portal.services.RegistroDuplicadoException;
import com.samuelcuero.mototaller.portal.services.ReglaNegocioException;

@Component
public class ApiErrorTranslator {

    public RuntimeException traducir(String servicioDestino, RestClientException ex) {
        if (ex instanceof RestClientResponseException respEx) {
            ApiErrorResponse err = extraerCuerpoError(respEx);
            int status = respEx.getStatusCode().value();
            String mensaje = (err != null && err.getMensaje() != null && !err.getMensaje().isBlank())
                    ? err.getMensaje()
                    : "El servicio " + servicioDestino + " rechazó la solicitud (HTTP " + status + ").";
            String campo = err != null ? err.getCampo() : null;
            String codigo = err != null ? err.getCodigo() : null;

            if (status == HttpStatus.NOT_FOUND.value()) {
                return new RecursoNoEncontradoException(mensaje);
            }
            if (status == HttpStatus.CONFLICT.value()) {
                if ("REGISTRO_DUPLICADO".equalsIgnoreCase(codigo) && campo != null && !campo.isBlank()) {
                    return new RegistroDuplicadoException(campo, mensaje);
                }
                return new ReglaNegocioException(campo, mensaje);
            }
            if (status == HttpStatus.BAD_REQUEST.value() || status == 422) {
                return new ReglaNegocioException(campo, mensaje);
            }
            if (status == HttpStatus.UNAUTHORIZED.value() || status == HttpStatus.FORBIDDEN.value()) {
                return new ComunicacionMicroservicioException(
                        servicioDestino,
                        "Rechazo de autenticación API Key frente a " + servicioDestino + ": " + mensaje,
                        ex);
            }
            return new ComunicacionMicroservicioException(
                    servicioDestino,
                    "El servicio " + servicioDestino + " no pudo completar la operación: " + mensaje,
                    ex);
        }

        return new ComunicacionMicroservicioException(
                servicioDestino,
                "No fue posible comunicarse con " + servicioDestino
                        + " (conexión rechazada o tiempo de espera agotado). Verifique que el servicio esté activo.",
                ex);
    }

    private ApiErrorResponse extraerCuerpoError(RestClientResponseException ex) {
        try {
            return ex.getResponseBodyAs(ApiErrorResponse.class);
        } catch (Exception ignored) {
            return null;
        }
    }
}

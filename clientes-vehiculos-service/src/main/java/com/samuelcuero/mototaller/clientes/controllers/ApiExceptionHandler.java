package com.samuelcuero.mototaller.clientes.controllers;

import jakarta.servlet.http.HttpServletRequest;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import com.samuelcuero.mototaller.clientes.dto.ApiErrorResponse;
import com.samuelcuero.mototaller.clientes.exceptions.RecursoNoEncontradoException;
import com.samuelcuero.mototaller.clientes.exceptions.ReferenciaExternaException;
import com.samuelcuero.mototaller.clientes.exceptions.RegistroDuplicadoException;
import com.samuelcuero.mototaller.clientes.exceptions.ReglaNegocioException;
import com.samuelcuero.mototaller.clientes.exceptions.ServicioDependienteException;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<ApiErrorResponse> noEncontrado(
            RecursoNoEncontradoException ex, HttpServletRequest req) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ApiErrorResponse(
                        404, "RECURSO_NO_ENCONTRADO", ex.getMessage(), null, req.getRequestURI()));
    }

    @ExceptionHandler(RegistroDuplicadoException.class)
    public ResponseEntity<ApiErrorResponse> duplicado(
            RegistroDuplicadoException ex, HttpServletRequest req) {
        ApiErrorResponse err = new ApiErrorResponse(
                409, "REGISTRO_DUPLICADO", ex.getMessage(), ex.getCampo(), req.getRequestURI());
        if (ex.getCampo() != null) {
            err.getErroresCampo().put(ex.getCampo(), ex.getMessage());
        }
        return ResponseEntity.status(HttpStatus.CONFLICT).body(err);
    }

    @ExceptionHandler(ReferenciaExternaException.class)
    public ResponseEntity<ApiErrorResponse> referenciaActiva(
            ReferenciaExternaException ex, HttpServletRequest req) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ApiErrorResponse(
                        409, "INTEGRIDAD_REFERENCIAL", ex.getMessage(), null, req.getRequestURI()));
    }

    @ExceptionHandler(ReglaNegocioException.class)
    public ResponseEntity<ApiErrorResponse> reglaNegocio(
            ReglaNegocioException ex, HttpServletRequest req) {
        ApiErrorResponse err = new ApiErrorResponse(
                400, "REGLA_NEGOCIO", ex.getMessage(), ex.getCampo(), req.getRequestURI());
        if (ex.getCampo() != null) {
            err.getErroresCampo().put(ex.getCampo(), ex.getMessage());
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(err);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> validacion(
            MethodArgumentNotValidException ex, HttpServletRequest req) {
        Map<String, String> campos = new LinkedHashMap<>();
        String primerMensaje = "Datos de entrada inválidos.";
        String primerCampo = null;
        for (FieldError fe : ex.getBindingResult().getFieldErrors()) {
            campos.putIfAbsent(fe.getField(), fe.getDefaultMessage());
            if (primerCampo == null) {
                primerCampo = fe.getField();
                primerMensaje = fe.getDefaultMessage();
            }
        }
        ApiErrorResponse err = new ApiErrorResponse(
                400, "VALIDACION_ENTRADA", primerMensaje, primerCampo, req.getRequestURI());
        err.setErroresCampo(campos);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(err);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiErrorResponse> integridadDatos(
            DataIntegrityViolationException ex, HttpServletRequest req) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ApiErrorResponse(
                        409,
                        "CONFLICTO_INTEGRIDAD",
                        "Conflicto de integridad en la base de datos (valor único o relación existente).",
                        null,
                        req.getRequestURI()));
    }

    @ExceptionHandler(ServicioDependienteException.class)
    public ResponseEntity<ApiErrorResponse> servicioDependiente(
            ServicioDependienteException ex, HttpServletRequest req) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(new ApiErrorResponse(
                        503,
                        "SERVICIO_DEPENDIENTE_NO_DISPONIBLE",
                        ex.getMessage(),
                        null,
                        req.getRequestURI()));
    }
}

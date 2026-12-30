package com.samuelcuero.mototaller.portal.controllers;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import com.samuelcuero.mototaller.portal.services.ComunicacionMicroservicioException;
import com.samuelcuero.mototaller.portal.services.RecursoNoEncontradoException;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RecursoNoEncontradoException.class)
    public String manejarRecursoNoEncontrado(
            RecursoNoEncontradoException ex,
            Model model,
            HttpServletResponse response) {
        response.setStatus(HttpStatus.NOT_FOUND.value());
        model.addAttribute("mensajeError", ex.getMessage());
        return "error/404";
    }

    @ExceptionHandler(ComunicacionMicroservicioException.class)
    public String manejarErrorComunicacion(
            ComunicacionMicroservicioException ex,
            Model model,
            HttpServletResponse response) {
        response.setStatus(HttpStatus.SERVICE_UNAVAILABLE.value());
        model.addAttribute("servicioDestino", ex.getServicioDestino());
        model.addAttribute("mensajeError", ex.getMessage());
        return "error/servicio-no-disponible";
    }
}

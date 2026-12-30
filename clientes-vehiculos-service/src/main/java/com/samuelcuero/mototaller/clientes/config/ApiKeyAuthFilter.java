package com.samuelcuero.mototaller.clientes.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class ApiKeyAuthFilter extends OncePerRequestFilter {

    public static final String HEADER_API_KEY = "X-MotoTaller-API-Key";
    public static final String HEADER_USER = "X-MotoTaller-User";
    private static final Logger log = LoggerFactory.getLogger(ApiKeyAuthFilter.class);

    private final String expectedApiKey;

    public ApiKeyAuthFilter(@Value("${mototaller.api.key}") String expectedApiKey) {
        this.expectedApiKey = expectedApiKey;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String uri = request.getRequestURI();
        return "GET".equalsIgnoreCase(request.getMethod()) && "/api/v1/health".equals(uri);
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        String providedKey = request.getHeader(HEADER_API_KEY);
        if (!esClaveValida(providedKey)) {
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            response.setCharacterEncoding(StandardCharsets.UTF_8.name());
            response.setContentType("application/json;charset=UTF-8");
            String body = String.format(
                    "{\"timestamp\":\"%s\",\"status\":401,\"codigo\":\"NO_AUTORIZADO\","
                            + "\"mensaje\":\"Acceso rechazado: cabecera X-MotoTaller-API-Key ausente o inválida.\","
                            + "\"campo\":null,\"erroresCampo\":{},\"ruta\":\"%s\"}",
                    LocalDateTime.now(),
                    request.getRequestURI().replace("\"", ""));
            response.getWriter().write(body);
            return;
        }

        String actor = request.getHeader(HEADER_USER);
        String principal = (actor != null && !actor.isBlank()) ? actor.trim() : "mototaller-internal-client";
        log.debug("Solicitud autenticada por API Key [{} {}] usuario={}",
                request.getMethod(), request.getRequestURI(), principal);

        var auth = new UsernamePasswordAuthenticationToken(
                principal,
                null,
                List.of(new SimpleGrantedAuthority("ROLE_API_CLIENT")));
        SecurityContextHolder.getContext().setAuthentication(auth);
        try {
            filterChain.doFilter(request, response);
        } finally {
            SecurityContextHolder.clearContext();
        }
    }

    private boolean esClaveValida(String provided) {
        if (provided == null || expectedApiKey == null || expectedApiKey.isBlank()) {
            return false;
        }
        return MessageDigest.isEqual(
                provided.getBytes(StandardCharsets.UTF_8),
                expectedApiKey.getBytes(StandardCharsets.UTF_8));
    }
}

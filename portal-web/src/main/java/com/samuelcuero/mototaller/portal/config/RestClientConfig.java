package com.samuelcuero.mototaller.portal.config;

import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    public static final String HEADER_API_KEY = "X-MotoTaller-API-Key";
    public static final String HEADER_USER = "X-MotoTaller-User";

    @Bean("clientesVehiculosRestClient")
    public RestClient clientesVehiculosRestClient(
            @Value("${mototaller.services.clientes-vehiculos.url}") String baseUrl,
            @Value("${mototaller.api.key}") String apiKey,
            @Value("${mototaller.http.connect-timeout-ms:2000}") int connectTimeoutMs,
            @Value("${mototaller.http.read-timeout-ms:4000}") int readTimeoutMs) {
        return crearCliente(baseUrl, apiKey, connectTimeoutMs, readTimeoutMs);
    }

    @Bean("mecanicosRestClient")
    public RestClient mecanicosRestClient(
            @Value("${mototaller.services.mecanicos.url}") String baseUrl,
            @Value("${mototaller.api.key}") String apiKey,
            @Value("${mototaller.http.connect-timeout-ms:2000}") int connectTimeoutMs,
            @Value("${mototaller.http.read-timeout-ms:4000}") int readTimeoutMs) {
        return crearCliente(baseUrl, apiKey, connectTimeoutMs, readTimeoutMs);
    }

    @Bean("catalogoRestClient")
    public RestClient catalogoRestClient(
            @Value("${mototaller.services.catalogo.url}") String baseUrl,
            @Value("${mototaller.api.key}") String apiKey,
            @Value("${mototaller.http.connect-timeout-ms:2000}") int connectTimeoutMs,
            @Value("${mototaller.http.read-timeout-ms:4000}") int readTimeoutMs) {
        return crearCliente(baseUrl, apiKey, connectTimeoutMs, readTimeoutMs);
    }

    @Bean("facturacionRestClient")
    public RestClient facturacionRestClient(
            @Value("${mototaller.services.facturacion.url}") String baseUrl,
            @Value("${mototaller.api.key}") String apiKey,
            @Value("${mototaller.http.connect-timeout-ms:2000}") int connectTimeoutMs,
            @Value("${mototaller.http.read-timeout-ms:4000}") int readTimeoutMs) {
        return crearCliente(baseUrl, apiKey, connectTimeoutMs, readTimeoutMs);
    }

    private RestClient crearCliente(
            String baseUrl, String apiKey, int connectTimeoutMs, int readTimeoutMs) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofMillis(connectTimeoutMs));
        factory.setReadTimeout(Duration.ofMillis(readTimeoutMs));

        ClientHttpRequestInterceptor userPropagator = (request, body, execution) -> {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.isAuthenticated() && auth.getName() != null) {
                request.getHeaders().set(HEADER_USER, auth.getName());
            } else {
                request.getHeaders().set(HEADER_USER, "portal-web");
            }
            return execution.execute(request, body);
        };

        return RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(factory)
                .defaultHeader(HEADER_API_KEY, apiKey)
                .requestInterceptor(userPropagator)
                .build();
    }
}

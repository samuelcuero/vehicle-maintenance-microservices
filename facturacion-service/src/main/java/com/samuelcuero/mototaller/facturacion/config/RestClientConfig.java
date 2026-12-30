package com.samuelcuero.mototaller.facturacion.config;

import java.net.http.HttpClient;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    @Bean("clientesVehiculosRestClient")
    public RestClient clientesVehiculosRestClient(
            @Value("${mototaller.services.clientes-vehiculos.url}") String baseUrl,
            @Value("${mototaller.api.key}") String apiKey,
            @Value("${mototaller.http.connect-timeout-ms:2000}") int connectTimeoutMs,
            @Value("${mototaller.http.read-timeout-ms:4000}") int readTimeoutMs) {
        return crearRestClient(baseUrl, apiKey, connectTimeoutMs, readTimeoutMs);
    }

    @Bean("mecanicosRestClient")
    public RestClient mecanicosRestClient(
            @Value("${mototaller.services.mecanicos.url}") String baseUrl,
            @Value("${mototaller.api.key}") String apiKey,
            @Value("${mototaller.http.connect-timeout-ms:2000}") int connectTimeoutMs,
            @Value("${mototaller.http.read-timeout-ms:4000}") int readTimeoutMs) {
        return crearRestClient(baseUrl, apiKey, connectTimeoutMs, readTimeoutMs);
    }

    @Bean("catalogoRestClient")
    public RestClient catalogoRestClient(
            @Value("${mototaller.services.catalogo.url}") String baseUrl,
            @Value("${mototaller.api.key}") String apiKey,
            @Value("${mototaller.http.connect-timeout-ms:2000}") int connectTimeoutMs,
            @Value("${mototaller.http.read-timeout-ms:4000}") int readTimeoutMs) {
        return crearRestClient(baseUrl, apiKey, connectTimeoutMs, readTimeoutMs);
    }

    private RestClient crearRestClient(
            String baseUrl, String apiKey, int connectTimeoutMs, int readTimeoutMs) {
        // HttpURLConnection (SimpleClientHttpRequestFactory) no soporta PATCH; se usa java.net.http.HttpClient.
        HttpClient httpClient = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .connectTimeout(Duration.ofMillis(connectTimeoutMs))
                .build();
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(httpClient);
        factory.setReadTimeout(Duration.ofMillis(readTimeoutMs));
        return RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(factory)
                .defaultHeader(ApiKeyAuthFilter.HEADER_API_KEY, apiKey)
                .defaultHeader(ApiKeyAuthFilter.HEADER_USER, "facturacion-service")
                .build();
    }
}

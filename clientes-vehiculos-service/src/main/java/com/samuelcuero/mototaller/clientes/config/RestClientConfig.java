package com.samuelcuero.mototaller.clientes.config;

import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    @Bean("facturacionRestClient")
    public RestClient facturacionRestClient(
            @Value("${mototaller.services.facturacion.url}") String baseUrl,
            @Value("${mototaller.api.key}") String apiKey,
            @Value("${mototaller.http.connect-timeout-ms:2000}") int connectTimeoutMs,
            @Value("${mototaller.http.read-timeout-ms:4000}") int readTimeoutMs) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofMillis(connectTimeoutMs));
        factory.setReadTimeout(Duration.ofMillis(readTimeoutMs));
        return RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(factory)
                .defaultHeader(ApiKeyAuthFilter.HEADER_API_KEY, apiKey)
                .defaultHeader(ApiKeyAuthFilter.HEADER_USER, "clientes-vehiculos-service")
                .build();
    }
}

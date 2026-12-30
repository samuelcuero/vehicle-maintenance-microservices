package com.samuelcuero.mototaller.facturacion;

import static org.assertj.core.api.Assertions.assertThat;

import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import com.samuelcuero.mototaller.facturacion.clients.ClientesVehiculosClient;
import com.samuelcuero.mototaller.facturacion.config.RestClientConfig;

/**
 * Verifica contra un servidor HTTP real que el cliente soporta PATCH
 * (HttpURLConnection no lo soporta) y envía la API Key.
 */
class PatchHttpRealTests {

    @Test
    void clienteEnviaPatchRealConApiKey() throws Exception {
        AtomicReference<String> metodo = new AtomicReference<>();
        AtomicReference<String> apiKey = new AtomicReference<>();
        AtomicReference<String> cuerpo = new AtomicReference<>();

        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/api/v1/vehiculos/10/kilometraje", ex -> {
            metodo.set(ex.getRequestMethod());
            apiKey.set(ex.getRequestHeaders().getFirst("X-MotoTaller-API-Key"));
            cuerpo.set(new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            byte[] resp = ("{\"vehiculoId\":10,\"clienteId\":1,\"placa\":\"KMN456\",\"marca\":\"Toyota\","
                    + "\"linea\":\"Corolla\",\"kilometrajeActual\":20000,\"estado\":true}")
                    .getBytes(StandardCharsets.UTF_8);
            ex.getResponseHeaders().add("Content-Type", "application/json");
            ex.sendResponseHeaders(200, resp.length);
            ex.getResponseBody().write(resp);
            ex.close();
        });
        server.start();
        try {
            String base = "http://127.0.0.1:" + server.getAddress().getPort();
            var cfg = new RestClientConfig();
            var rest = cfg.clientesVehiculosRestClient(base, "test-api-key", 2000, 4000);
            var client = new ClientesVehiculosClient(rest);

            var resultado = client.actualizarKilometrajeVehiculo(10L, 20000);

            assertThat(metodo.get()).isEqualTo("PATCH");
            assertThat(apiKey.get()).isEqualTo("test-api-key");
            assertThat(cuerpo.get()).contains("20000");
            assertThat(resultado.kilometrajeActual()).isEqualTo(20000);
        } finally {
            server.stop(0);
        }
    }
}

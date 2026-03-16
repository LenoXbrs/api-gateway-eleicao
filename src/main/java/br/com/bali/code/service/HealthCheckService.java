package br.com.bali.code.service;

import br.com.bali.code.model.ServerInfo;
import br.com.bali.code.model.ServerStatus;
import io.quarkus.scheduler.Scheduled;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.logging.Logger;

@ApplicationScoped
public class HealthCheckService {

    private static final Logger LOG = Logger.getLogger(HealthCheckService.class.getName());

    @Inject
    ServerRegistryService registry;

    @Inject
    ElectionService electionService;

    // A cada 5 segundos verifica a saúde de todos os nós registrados
    @Scheduled(every = "5s", identity = "health-check-job")
    public void performHealthCheck() {
        boolean statusChanged = false;

        for (ServerInfo server : registry.getAllServers()) {
            ServerStatus oldStatus = server.getStatus();
            boolean isHealthy = checkServerHealth(server.getUrl());

            if (isHealthy) {
                if (oldStatus == ServerStatus.DOWN) {
                    LOG.info("Servidor recuperado: " + server.getName());
                    // Nó voltou à vida. Por padrão entra como REPLICA.
                    // A eleição posterior decide se ele vira primário.
                    registry.updateServerStatus(server.getName(), ServerStatus.REPLICA);
                    statusChanged = true;
                }
            } else {
                if (oldStatus != ServerStatus.DOWN) {
                    LOG.warning("Servidor caiu ou não está respondendo: " + server.getName());
                    registry.updateServerStatus(server.getName(), ServerStatus.DOWN);
                    statusChanged = true;
                }
            }
        }

        // Se o status de QUALQUER nó mudou (caiu ou voltou), disparamos a eleição
        // Isso cobre tanto "primária caiu, replica1 assume" quanto "primária antiga voltou, ela vira primária de novo"
        if (statusChanged) {
            electionService.triggerElection();
        }
    }

    private boolean checkServerHealth(String url) {
        try {
            HttpClient client = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofMillis(2000))
                    .build();

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url + "/health"))
                    .timeout(Duration.ofMillis(3000))
                    .GET()
                    .build();

            HttpResponse<Void> response = client.send(request, HttpResponse.BodyHandlers.discarding());
            return response.statusCode() == 200;
        } catch (Exception e) {
            // Em caso de Connection Refused, Timeout, etc., o nó está inalcançável
            LOG.warning("Health check falhou para " + url + ": " + e.getMessage());
            return false;
        }
    }
}

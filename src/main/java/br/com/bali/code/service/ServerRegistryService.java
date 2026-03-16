package br.com.bali.code.service;

import br.com.bali.code.model.ServerInfo;
import br.com.bali.code.model.ServerStatus;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.logging.Logger;

@ApplicationScoped
public class ServerRegistryService {

    private static final Logger LOG = Logger.getLogger(ServerRegistryService.class.getName());

    private final List<ServerInfo> servers = new CopyOnWriteArrayList<>();

    // Propriedades injetadas do application.properties / vars de ambiente
    @ConfigProperty(name = "gateway.servers.primaria.url", defaultValue = "http://localhost:8081")
    String primariaUrl;

    @ConfigProperty(name = "gateway.servers.primaria.priority", defaultValue = "0")
    int primariaPriority;

    @ConfigProperty(name = "gateway.servers.replica1.url", defaultValue = "http://localhost:8082")
    String replica1Url;

    @ConfigProperty(name = "gateway.servers.replica1.priority", defaultValue = "1")
    int replica1Priority;

    @ConfigProperty(name = "gateway.servers.replica2.url", defaultValue = "http://localhost:8083")
    String replica2Url;

    @ConfigProperty(name = "gateway.servers.replica2.priority", defaultValue = "2")
    int replica2Priority;

    void onStart(@Observes StartupEvent ev) {
        LOG.info("Inicializando registro de servidores...");

        // Registra os 3 servidores definidos na configuração
        // Inicialmente começam como DOWN até que o HealthCheck os valide
        servers.add(new ServerInfo("primaria", primariaUrl, primariaPriority, ServerStatus.DOWN));
        servers.add(new ServerInfo("replica1", replica1Url, replica1Priority, ServerStatus.DOWN));
        servers.add(new ServerInfo("replica2", replica2Url, replica2Priority, ServerStatus.DOWN));

        // Ordena por prioridade (menor número = maior prioridade)
        servers.sort(Comparator.comparingInt(ServerInfo::getPriority));
        
        LOG.info("Servidores registrados com sucesso: " + servers.size());
    }

    public List<ServerInfo> getAllServers() {
        return new ArrayList<>(servers);
    }

    public Optional<ServerInfo> getCurrentPrimary() {
        return servers.stream()
            .filter(s -> s.getStatus() == ServerStatus.PRIMARY)
            .findFirst();
    }

    public void updateServerStatus(String name, ServerStatus newStatus) {
        servers.stream()
            .filter(s -> s.getName().equals(name))
            .findFirst()
            .ifPresent(server -> {
                if (server.getStatus() != newStatus) {
                    LOG.info(String.format("Status do servidor '%s' alterado: %s -> %s", 
                        name, server.getStatus(), newStatus));
                    server.setStatus(newStatus);
                }
            });
    }
}

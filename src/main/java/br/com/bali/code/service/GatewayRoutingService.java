package br.com.bali.code.service;

import br.com.bali.code.client.ServerRestClient;
import br.com.bali.code.model.DataPayload;
import br.com.bali.code.model.ServerInfo;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.rest.client.RestClientBuilder;

import java.net.URI;
import java.util.Optional;
import java.util.logging.Logger;

@ApplicationScoped
public class GatewayRoutingService {

    private static final Logger LOG = Logger.getLogger(GatewayRoutingService.class.getName());

    @Inject
    ServerRegistryService registry;

    /**
     * Roteia a requisição de salvamento para o atual servidor primário.
     */
    public Response routeSaveToPrimary(DataPayload payload) {
        Optional<ServerInfo> primaryOpt = registry.getCurrentPrimary();

        if (primaryOpt.isEmpty()) {
            LOG.severe("Falha no roteamento: Nenhum servidor primário está disponível para processar a requisição.");
            // Retorna 503 Service Unavailable
            throw new WebApplicationException("Nenhum servidor disponível. Tente novamente mais tarde.", Response.Status.SERVICE_UNAVAILABLE);
        }

        ServerInfo primary = primaryOpt.get();
        LOG.info(String.format("Roteando requisição POST /save para nó primário: %s (%s)", primary.getName(), primary.getUrl()));

        try {
            ServerRestClient client = RestClientBuilder.newBuilder()
                    .baseUri(URI.create(primary.getUrl()))
                    .build(ServerRestClient.class);

            // Requisita ao primário. O Quarkus tratará a desserialização e retorno.
            return client.save(payload);
        } catch (Exception e) {
            LOG.severe("Erro ao comunicar com o servidor primário atual: " + e.getMessage());
            // Como o primário falhou durante a requisição, o health-check vai pegá-lo na próxima rodada
            // e iniciar nova eleição. Para o cliente atual, falhamos com 502 Bad Gateway.
            throw new WebApplicationException("Erro de comunicação com o servidor primário ativo.", Response.Status.BAD_GATEWAY);
        }
    }
}

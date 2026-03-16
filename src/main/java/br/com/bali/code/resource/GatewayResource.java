package br.com.bali.code.resource;

import br.com.bali.code.model.DataPayload;
import br.com.bali.code.model.ServerInfo;
import br.com.bali.code.service.GatewayRoutingService;
import br.com.bali.code.service.ServerRegistryService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

@Path("/gateway")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class GatewayResource {

    @Inject
    GatewayRoutingService routingService;

    @Inject
    ServerRegistryService registryService;

    /**
     * Endpoint central onde o cliente manda dados para salvar.
     * Repassa para o primário ativo.
     */
    @POST
    @Path("/save")
    public Response save(DataPayload payload) {
        return routingService.routeSaveToPrimary(payload);
    }

    /**
     * Endpoint para monitoramento do gateway — retorna a lista de todos os servidores e seus status.
     * Útil pra visualização.
     */
    @GET
    @Path("/status")
    public List<ServerInfo> getStatus() {
        return registryService.getAllServers();
    }

    /**
     * Endpoint para verificar se o próprio gateway está on.
     */
    @GET
    @Path("/health")
    public Response health() {
        return Response.ok()
                       .entity("{\"status\": \"UP\", \"role\": \"API_GATEWAY\"}")
                       .build();
    }
}

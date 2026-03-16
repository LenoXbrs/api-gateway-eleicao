package br.com.bali.code.resource;

import br.com.bali.code.service.ElectionService;
import br.com.bali.code.service.HealthCheckService;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.Response;
import java.util.logging.Logger;

@Path("/admin")
public class AdminResource {

    private static final Logger LOG = Logger.getLogger(AdminResource.class.getName());

    @Inject
    ElectionService electionService;

    @Inject
    HealthCheckService healthCheckService;

    /**
     * Força o gatilho da eleição. Útil para debug e simulação.
     */
    @GET
    @Path("/force-election")
    public Response forceElection() {
        LOG.info("Forçando eleição manualmente via endpoint /admin/force-election...");
        boolean sucesso = electionService.triggerElection();
        
        if (sucesso) {
            return Response.ok("Eleição finalizada com sucesso. Verifique os logs.").build();
        } else {
            return Response.status(503).entity("Falha na eleição: nenhum nó apto.").build();
        }
    }

    /**
     * Força o gatilho do health-check.
     */
    @GET
    @Path("/force-health-check")
    public Response forceHealthCheck() {
        LOG.info("Forçando health-check manualmente via /admin/force-health-check...");
        healthCheckService.performHealthCheck();
        return Response.ok("Health Check executado com sucesso.").build();
    }
}

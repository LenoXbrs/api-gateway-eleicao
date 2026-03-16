package br.com.bali.code.client;

import br.com.bali.code.model.DataPayload;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

/**
 * REST Client MicroProfile para comunicar com os servidores (primária/réplicas).
 * A baseUri é definida dinamicamente — não usamos @RegisterRestClient com URL fixa.
 * Em vez disso, instanciamos via RestClientBuilder.newBuilder() passando a URL em runtime.
 */
@RegisterRestClient
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface ServerRestClient {

    /**
     * Verifica se o servidor está respondendo.
     * Cada servidor deve expor GET /health.
     */
    @GET
    @Path("/health")
    @Produces(MediaType.TEXT_PLAIN)
    Response health();

    /**
     * Envia dados para o servidor primário salvar.
     * O primário então replica para as réplicas.
     */
    @POST
    @Path("/save")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    Response save(DataPayload payload);

    /**
     * Solicita ao servidor que replique os dados recebidos.
     * Chamado pelo primário nas réplicas (repassado pelo gateway quando necessário).
     */
    @POST
    @Path("/replicate")
    @Consumes(MediaType.APPLICATION_JSON)
    Response replicate(DataPayload payload);
}

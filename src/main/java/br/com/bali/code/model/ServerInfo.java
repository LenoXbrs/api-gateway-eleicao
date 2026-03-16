package br.com.bali.code.model;

/**
 * Informações de um servidor registrado no gateway.
 * Mantido em memória pelo ServerRegistryService.
 */
public class ServerInfo {

    private final String name;
    private final String url;
    private final int priority; // menor = maior prioridade (0 = primária original)
    private volatile ServerStatus status;

    public ServerInfo(String name, String url, int priority, ServerStatus status) {
        this.name = name;
        this.url = url;
        this.priority = priority;
        this.status = status;
    }

    // ---- Getters ----

    public String getName() {
        return name;
    }

    public String getUrl() {
        return url;
    }

    public int getPriority() {
        return priority;
    }

    public ServerStatus getStatus() {
        return status;
    }

    // ---- Mutação de status (thread-safe via volatile) ----

    public void setStatus(ServerStatus status) {
        this.status = status;
    }

    public boolean isAvailable() {
        return status == ServerStatus.PRIMARY || status == ServerStatus.REPLICA;
    }

    @Override
    public String toString() {
        return "ServerInfo{name='" + name + "', url='" + url + "', priority=" + priority + ", status=" + status + "}";
    }
}

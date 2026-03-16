package br.com.bali.code.service;

import br.com.bali.code.model.ServerInfo;
import br.com.bali.code.model.ServerStatus;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;

@ApplicationScoped
public class ElectionService {

    private static final Logger LOG = Logger.getLogger(ElectionService.class.getName());

    @Inject
    ServerRegistryService registry;

    /**
     * Executa o algoritmo de eleição por prioridade.
     * Deve ser chamado sempre que um nó cair ou retornar.
     * Retorna true se um primário foi eleito com sucesso, false se todos caíram.
     */
    public synchronized boolean triggerElection() {
        LOG.info("--- Iniciando algoritmo de eleição de líder ---");

        List<ServerInfo> servers = registry.getAllServers(); // já vêm ordenados por prioridade
        ServerInfo novoPrimario = null;

        // 1. Procura o servidor DISPONÍVEL com maior prioridade (menor número)
        for (ServerInfo server : servers) {
            // Se o nó não está DOWN, ele é candidato
            if (server.getStatus() != ServerStatus.DOWN) {
                novoPrimario = server;
                break; // Achou! Como a lista está ordenada, este é o de maior prioridade
            }
        }

        if (novoPrimario == null) {
            LOG.severe("ALERTA CRÍTICO: Nenhum servidor disponível na rede no momento! O Gateway não tem primário.");
            return false;
        }

        LOG.info("O nó eleito como primário é: " + novoPrimario.getName() + " (Prioridade: " + novoPrimario.getPriority() + ")");

        // 2. Atualiza os status: o eleito vira PRIMARY, os outros disponíveis viram REPLICA
        for (ServerInfo server : servers) {
            if (server.getStatus() == ServerStatus.DOWN) {
                continue; // Permanece down
            }
            
            if (server.getName().equals(novoPrimario.getName())) {
                server.setStatus(ServerStatus.PRIMARY);
            } else {
                // Se algum dos outros era PRIMARY (e.g. primário antigo que voltou), agora ele é REPLICA
                server.setStatus(ServerStatus.REPLICA);
            }
        }

        LOG.info("--- Eleição concluída ---");
        return true;
    }
}

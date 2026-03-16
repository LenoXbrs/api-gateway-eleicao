package br.com.bali.code.model;

/**
 * Representa o status de um servidor no sistema distribuído.
 */
public enum ServerStatus {
    /** Servidor primário ativo — recebe todas as gravações. */
    PRIMARY,
    /** Réplica — sincronizada com o primário, pronta para assumir. */
    REPLICA,
    /** Servidor não está respondendo (timeout ou HTTP 5xx). */
    DOWN
}

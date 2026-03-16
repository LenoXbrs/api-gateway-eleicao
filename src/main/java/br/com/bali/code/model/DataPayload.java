package br.com.bali.code.model;

/**
 * DTO de dados que o cliente envia para ser salvo/replicado.
 */
public class DataPayload {

    public String key;
    public String value;

    public DataPayload() {
    }

    public DataPayload(String key, String value) {
        this.key = key;
        this.value = value;
    }
}

package br.com.petstay.model;

public enum Especie {
    CAO("Cão"),
    GATO("Gato"),
    OUTRO("Outro");

    private final String descricao;

    Especie(String descricao) {
        this.descricao = descricao;
    }

    @Override
    public String toString() {
        return descricao;
    }
}

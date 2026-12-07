package br.com.petstay.model;

public enum Porte {
    PEQUENO("Pequeno"),
    MEDIO("Médio"),
    GRANDE("Grande");

    private final String descricao;

    Porte(String descricao) {
        this.descricao = descricao;
    }

    /**
     * Uma acomodação comporta pets do seu porte ou de portes menores.
     */
    public boolean comporta(Porte portePet) {
        return portePet != null && portePet.ordinal() <= this.ordinal();
    }

    @Override
    public String toString() {
        return descricao;
    }
}

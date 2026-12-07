package br.com.petstay.model;

import java.util.EnumSet;
import java.util.Set;

public enum StatusReserva {
    RESERVADA("Reservada"),
    EM_ANDAMENTO("Hospedado"),
    FINALIZADA("Finalizada"),
    CANCELADA("Cancelada");

    /** Status que ocupam uma acomodação no período da reserva. */
    public static final Set<StatusReserva> OCUPAM_ACOMODACAO = EnumSet.of(RESERVADA, EM_ANDAMENTO);

    private final String descricao;

    StatusReserva(String descricao) {
        this.descricao = descricao;
    }

    public boolean ocupaAcomodacao() {
        return OCUPAM_ACOMODACAO.contains(this);
    }

    @Override
    public String toString() {
        return descricao;
    }
}

package br.com.petstay.model;

/**
 * Contrato comum às entidades persistentes, permitindo que repositórios e
 * controllers genéricos trabalhem com qualquer entidade que possua um id.
 */
public interface Identificavel {

    Long getId();
}

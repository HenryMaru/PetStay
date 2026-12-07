package br.com.petstay.service;

/**
 * Violação de uma regra de negócio (ex.: excluir um pet que possui reservas).
 */
public class NegocioException extends RuntimeException {

    public NegocioException(String mensagem) {
        super(mensagem);
    }
}

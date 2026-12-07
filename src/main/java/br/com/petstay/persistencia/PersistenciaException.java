package br.com.petstay.persistencia;

/**
 * Falha ao acessar o banco de dados, já com uma mensagem compreensível ao usuário.
 */
public class PersistenciaException extends RuntimeException {

    public PersistenciaException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
